/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.client.body;

import com.github.stephengold.joltjni.readonly.Vec3Arg;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.client.render.HeldItemRenderer;
import org.clwn.interactivemc.builtin.body.DefaultPlayerAvatarBody;
import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.client.physics.render.BodyRenderer;
import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.util.math.Quat;
import org.clwn.interactivity.api.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.*;

// todo: I don't like this bullshit
public class DefaultPlayerBodyRenderer implements BodyRenderer<DefaultPlayerBodyRenderer.State> {
    /**
     * How far the corner of a bend may stick out, as a multiple of the limb's half width. A miter reaches
     * 1 / cos(bend / 2), which goes to infinity at a full fold.
     */
    private static final float MAX_STRETCH = 1.4f;

    /**
     * Between these bend angles the corner goes from the capped miter to a bevel at the limb's own width, as even a
     * capped miter makes spikes at deep bends.
     */
    private static final float BEVEL_FROM = (float) Math.toRadians(70);
    private static final float BEVEL_TO = (float) Math.toRadians(120);

    /**
     * How far from a joint, in pixels, a part bends at least. The rest of it stays a rigid block.
     */
    private static final float BEND_ZONE = 1.5f;

    /**
     * Against z-fighting at the joints, where the sides of both parts lie in the same plane: every part further from the
     * body is this many pixels wider on each side (forearm and shin 1 times, hand 2 times), so one of them always wins.
     */
    private static final float DEPTH_SEPARATION = 0.05f;

    private static final long FORGET_AFTER_NANOS = 1_000_000_000L;

    /**
     * Where every part is and where its limb points, per player. Parts write it in extract and their neighbours read it in submit.
     */
    private static final Map<UUID, PlayerBones> BONES = new HashMap<>();

    private static final class PlayerBones {
        /**
         * The rotation of the body times the rest rotation of its mesh.
         */
        final Map<PlayerAvatarPart, Quaternionf> rotations = new EnumMap<>(PlayerAvatarPart.class);
        final Map<PlayerAvatarPart, Quaternionf> bodyRotations = new EnumMap<>(PlayerAvatarPart.class);
        final Map<PlayerAvatarPart, Vector3d> positions = new EnumMap<>(PlayerAvatarPart.class);
        long lastUpdate;
    }

    @Override
    public State createState() {
        return new State();
    }

    @Override
    public void extract(ExtractionContext context, Body body, State state) {
        state.part = null;
        if (!(body instanceof DefaultPlayerAvatarBody rigidBody) || rigidBody.getAvatarPart() == null) {
            return;
        }

        UUID playerId = rigidBody.getPlayerId();
        PlayerSkin skin = getSkin(playerId);
        PlayerAvatarPart bodyPart = rigidBody.getAvatarPart();

        state.playerId = playerId;
        state.bodyPart = bodyPart;
        state.slim = skin.model() == PlayerSkin.Model.SLIM;
        state.part = PlayerMesh.get(bodyPart, state.slim);
        state.texture = skin.texture();
        state.scale = rigidBody.getScale();
        state.packedLight = context.getPackedLight();

        state.player = Minecraft.getInstance().level.getPlayerByUUID(playerId) instanceof AbstractClientPlayer player ? player : null;
        state.heldItemArm = switch (bodyPart) {
            case RIGHT_WRIST -> HumanoidArm.RIGHT;
            case LEFT_WRIST -> HumanoidArm.LEFT;
            default -> null;
        };
        Vec3Arg trackingOffset = rigidBody.getTrackingOffset();
        state.trackingOffset.set(trackingOffset.getX(), trackingOffset.getY(), trackingOffset.getZ());

        long now = System.nanoTime();
        BONES.values().removeIf(bones -> now - bones.lastUpdate > FORGET_AFTER_NANOS);

        state.bones = BONES.computeIfAbsent(playerId, id -> new PlayerBones());
        state.bones.lastUpdate = now;

        Quat rotation = context.getPose().getRotation();
        Quaternionf bodyRotation = state.bones.bodyRotations.computeIfAbsent(bodyPart, part -> new Quaternionf())
                .set(rotation.getX(), rotation.getY(), rotation.getZ(), rotation.getW());
        state.bones.rotations.computeIfAbsent(bodyPart, part -> new Quaternionf()).set(bodyRotation).mul(state.part.rest());
        Vec3d position = context.getPose().getPosition();
        state.bones.positions.computeIfAbsent(bodyPart, part -> new Vector3d()).set(position.getX(), position.getY(), position.getZ());
    }

    @Override
    public void submit(State state, RenderContext context) {
        if (state.part == null || (
                state.bodyPart == PlayerAvatarPart.HEAD
                        && state.playerId.equals(Minecraft.getInstance().player.getUUID())
                        && InteractivityClientAPI.getInstance().getRenderPassChecker().isFirstPerson()
        )) {
            return;
        }

        PoseStack poseStack = context.lowLevel().getPoseStack();
        MultiBufferSource bufferSource = context.lowLevel().getBufferSource();
        if (state.heldItemArm != null && state.player != null) {
            // The dispatcher left the pose stack at the center of the body. The tracked hand is where the controller is
            poseStack.pushPose();
            poseStack.translate(-state.trackingOffset.x, -state.trackingOffset.y, -state.trackingOffset.z);
            poseStack.scale(state.scale, state.scale, state.scale);
            HeldItemRenderer.render(poseStack, bufferSource, state.player, state.heldItemArm, state.packedLight);
            poseStack.popPose();
        }

        // Move the pose stack to the origin of the mesh and straighten the limb
        float toBlocks = PlayerMesh.PIXEL * state.scale;
        poseStack.translate(state.part.origin().x * toBlocks, state.part.origin().y * toBlocks, state.part.origin().z * toBlocks);
        poseStack.mulPose(state.part.rest());

        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(state.texture));
        // Both parts of a joint compute the same corner, stretch and twist from the same rotation, so their cuts still meet
        List<PlayerMesh.Joint> joints = state.part.joints();
        float[] twists = new float[joints.size()];
        float[] stretches = new float[joints.size()];
        Quaternionf[] swings = new Quaternionf[joints.size()];
        for (int joint = 0; joint < swings.length; joint++) {
            Quaternionf toNeighbour = rotationToNeighbour(state, joints.get(joint).neighbour());
            if (toNeighbour == null) {
                continue;
            }

            twists[joint] = halfTwist(toNeighbour);
            Quaternionf swing = swingAtJoint(toNeighbour, twists[joint]);
            float bend = 2f * (float) Math.acos(Math.min(1f, Math.abs(swing.w)));
            swings[joint] = swing;
            float miter = Math.min(MAX_STRETCH, 1f / Math.max(0.05f, (float) Math.cos(bend / 2f)));
            stretches[joint] = miter + (1f - miter) * smoothstep(BEVEL_FROM, BEVEL_TO, bend);
        }

        // Widens the part around its limb (Y), relative to a 2 pixel half width. At a cut both parts take the width of
        // the wider one, so that the cuts still meet
        int level = limbLevel(state.bodyPart);
        float widen = widthOf(level);
        float[] jointWidths = new float[joints.size()];
        // The physics never holds a joint exactly together, and the client extrapolates every body on its own, so both
        // cuts move halfway to where the other part has the joint
        Vector3f[] offsets = new Vector3f[joints.size()];
        Quaternionf toMesh = new Quaternionf(state.bones.rotations.get(state.bodyPart)).conjugate();
        for (int joint = 0; joint < joints.size(); joint++) {
            jointWidths[joint] = widthOf(Math.max(level, limbLevel(joints.get(joint).neighbour())));
            offsets[joint] = jointOffset(state, joints.get(joint), toBlocks, toMesh);
        }

        Vector3f position = new Vector3f();
        Vector3f corner = new Vector3f();
        Vector3f normal = new Vector3f();

        // The zone is at least twice as long as the corner moves the cut along the limb. On the inside of the bend the
        // cut moves towards the next ring, and a shorter zone would push it past that ring, folding the side faces over.
        // It ends at the other end of the part at most, so the cut of another joint there, and the tip of a hand, stay put
        float[] zones = new float[joints.size()];
        for (int joint = 0; joint < zones.length; joint++) {
            float shift = 0f;
            float length = 0f;
            for (PlayerMesh.Vertex vertex : state.part.vertices()) {
                float distance = Math.abs(vertex.y() - joints.get(joint).y());
                length = Math.max(length, distance);
                if (swings[joint] != null && distance < 1e-3f) {
                    moveToCorner(corner.set(vertex.x() * jointWidths[joint], 0f, vertex.z() * jointWidths[joint]), swings[joint], stretches[joint]);
                    shift = Math.max(shift, Math.abs(corner.y));
                }
            }
            zones[joint] = Math.min(length, Math.max(BEND_ZONE, 2f * shift));
        }

        float[] weights = new float[joints.size()];
        for (PlayerMesh.Vertex vertex : state.part.vertices()) {
            float width = widen;
            for (int joint = 0; joint < weights.length; joint++) {
                weights[joint] = Math.max(0f, 1f - Math.abs(vertex.y() - joints.get(joint).y()) / zones[joint]);
                width += (jointWidths[joint] - widen) * weights[joint];
            }
            float x = vertex.x() * width;
            float z = vertex.z() * width;
            position.set(x, vertex.y(), z);
            normal.set(vertex.nx(), vertex.ny(), vertex.nz());

            float twist = 0f;
            for (int joint = 0; joint < swings.length; joint++) {
                if (swings[joint] == null) {
                    continue;
                }

                // The twist winds up over the whole part, as squeezed into the bend zone it folds the faces there
                twist += twists[joint] * vertex.jointWeights()[joint];
                if (weights[joint] <= 0f) {
                    continue;
                }

                // The whole face leans to the corner, so that it stays flat
                moveToCorner(corner.set(x, 0f, z), swings[joint], stretches[joint]);
                position.add((corner.x - x) * weights[joint], corner.y * weights[joint], (corner.z - z) * weights[joint]);
            }
            position.rotateY(twist);
            normal.rotateY(twist);
            for (int joint = 0; joint < offsets.length; joint++) {
                if (offsets[joint] != null) {
                    position.fma(vertex.jointWeights()[joint], offsets[joint]);
                }
            }

            buffer.addVertex(pose, position.x * toBlocks, position.y * toBlocks, position.z * toBlocks)
                    .setColor(255, 255, 255, 255)
                    .setUv(vertex.u(), vertex.v())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(state.packedLight)
                    .setNormal(pose, normal.x, normal.y, normal.z);
        }
    }

    /**
     * @return how many joints the part is away from the body, see {@link #DEPTH_SEPARATION}
     */
    private static int limbLevel(PlayerAvatarPart bodyPart) {
        return switch (bodyPart) {
            case RIGHT_FOREARM, LEFT_FOREARM, RIGHT_SHIN, LEFT_SHIN -> 1;
            case RIGHT_WRIST, LEFT_WRIST -> 2;
            default -> 0;
        };
    }

    private static float widthOf(int limbLevel) {
        return 1f + limbLevel * DEPTH_SEPARATION / 2f;
    }

    /**
     * @return half the way from where this part has the joint to where its neighbour has it, in pixels in mesh space,
     * {@code null} if the neighbour was not seen yet
     */
    private static @Nullable Vector3f jointOffset(State state, PlayerMesh.Joint joint, float toBlocks, Quaternionf toMesh) {
        PlayerMesh.Part neighbourPart = PlayerMesh.get(joint.neighbour(), state.slim);
        Vector3d own = pivot(state.bones, state.bodyPart, state.part, joint.y(), toBlocks);
        Vector3d theirs = null;
        for (PlayerMesh.Joint back : neighbourPart.joints()) {
            if (back.neighbour() == state.bodyPart) {
                theirs = pivot(state.bones, joint.neighbour(), neighbourPart, back.y(), toBlocks);
            }
        }
        if (own == null || theirs == null) {
            return null;
        }

        Vector3f offset = new Vector3f((float) (theirs.x - own.x), (float) (theirs.y - own.y), (float) (theirs.z - own.z));
        return toMesh.transform(offset.mul(0.5f / toBlocks));
    }

    /**
     * @param y where the joint is on the limb of the part
     * @return where the part has the joint in the world, {@code null} if the part was not seen yet
     */
    private static @Nullable Vector3d pivot(PlayerBones bones, PlayerAvatarPart bodyPart, PlayerMesh.Part part, float y, float toBlocks) {
        Vector3d position = bones.positions.get(bodyPart);
        Quaternionf rotation = bones.bodyRotations.get(bodyPart);
        if (position == null || rotation == null) {
            return null;
        }

        Vector3f local = rotation.transform(part.rest().transform(new Vector3f(0f, y, 0f)).add(part.origin()).mul(toBlocks));
        return new Vector3d(position).add(local);
    }

    private static float smoothstep(float from, float to, float value) {
        float t = Math.clamp((value - from) / (to - from), 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private static PlayerSkin getSkin(UUID playerId) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(playerId);
        return info != null ? info.getSkin() : DefaultPlayerSkin.get(playerId);
    }

    /**
     * @return how the neighbour is turned relative to this part, {@code null} if the neighbour was not seen yet
     */
    private static Quaternionf rotationToNeighbour(State state, PlayerAvatarPart neighbourPart) {
        Quaternionf neighbour = state.bones.rotations.get(neighbourPart);
        return neighbour == null ? null : new Quaternionf(state.bones.rotations.get(state.bodyPart)).invert().mul(neighbour);
    }

    /**
     * The rotation to the neighbour is {@code swing * twist}, where the twist is around the limb, which is the Y axis.
     * Only the swing bends the limb. Both parts take half of the twist, so the arm winds up towards the joint instead of the
     * surfaces of the parts being turned against each other there.
     *
     * @return half of the twist angle, the neighbour gets the same value with the opposite sign
     */
    private static float halfTwist(Quaternionf toNeighbour) {
        // A bend of 180 degrees has no twist that could be told apart from the swing
        if (toNeighbour.y * toNeighbour.y + toNeighbour.w * toNeighbour.w < 1e-6f) {
            return 0f;
        }

        // The same rotation with a non-negative w, so that it is the shorter way around
        float sign = toNeighbour.w < 0f ? -1f : 1f;
        return (float) Math.atan2(sign * toNeighbour.y, sign * toNeighbour.w);
    }

    /**
     * @return the swing between both parts after each of them has turned by half of the twist, which has no twist left
     */
    private static Quaternionf swingAtJoint(Quaternionf toNeighbour, float halfTwist) {
        Quaternionf undoTwist = new Quaternionf().rotationY(-halfTwist);
        return new Quaternionf(undoTwist).mul(toNeighbour).mul(undoTwist);
    }

    /**
     * Moves a vertex on the cut of a joint to the corner where the surfaces of both parts meet.
     * <p>
     * The same vertex of the neighbour, seen from this part, is at {@code toNeighbour * position}. The point halfway
     * between them is on the bisector of the bend, but too close to the joint by cos(angle / 2). Dividing by that puts
     * it at the vertex's own distance from the bend axis, which is then multiplied by {@code stretch} (a miter corner
     * would be 1 / cos(angle / 2)). The neighbour does the same with the inverse rotation and ends up at the same point,
     * so no gap can open.
     */
    static void moveToCorner(Vector3f position, Quaternionf toNeighbour, float stretch) {
        // The same rotation with a non-negative w, so that it is the shorter way around. w is cos(angle / 2)
        float sign = toNeighbour.w < 0f ? -1f : 1f;
        float cos = sign * toNeighbour.w;
        float sin = (float) Math.sqrt(Math.max(0f, 1f - cos * cos));
        if (sin < 1e-3f) {
            return;
        }

        Vector3f axis = new Vector3f(toNeighbour.x, toNeighbour.y, toNeighbour.z).mul(sign / sin);
        Vector3f onAxis = axis.mul(axis.dot(position));
        Vector3f halfway = toNeighbour.transform(position, new Vector3f()).add(position).mul(0.5f);

        position.set(halfway).sub(onAxis).mul(stretch / Math.max(0.05f, cos)).add(onAxis);
    }

    public static final class State {
        private UUID playerId;
        private @Nullable AbstractClientPlayer player;
        private @Nullable HumanoidArm heldItemArm;
        private final Vector3f trackingOffset = new Vector3f();
        private PlayerMesh.Part part;
        private boolean slim;
        private PlayerAvatarPart bodyPart;
        private ResourceLocation texture;
        private PlayerBones bones;
        private float scale;
        private int packedLight;
    }
}