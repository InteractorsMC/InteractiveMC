/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.client.body;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.builtin.body.DefaultPlayerAvatarBody;
import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.client.physics.render.BodyRenderer;
import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.util.math.Quat;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

// todo: I don't like this bullshit
public class DefaultPlayerBodyRenderer implements BodyRenderer<DefaultPlayerBodyRenderer.State> {
    /**
     * Limits how far a joint corner may reach, as very sharp bends would make it go to infinity.
     */
    private static final float MAX_MITER = 4f;

    private static final long FORGET_AFTER_NANOS = 1_000_000_000L;

    /**
     * Where the limb of every part points, per player. Parts write it in extract and their neighbours read it in submit.
     */
    private static final Map<UUID, PlayerBones> BONES = new HashMap<>();

    private static final class PlayerBones {
        final Map<PlayerAvatarPart, Quaternionf> rotations = new EnumMap<>(PlayerAvatarPart.class);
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
        state.part = PlayerMesh.get(bodyPart, skin.model() == PlayerSkin.Model.SLIM);
        state.texture = skin.texture();
        state.scale = rigidBody.getScale();
        state.packedLight = context.getPackedLight();

        long now = System.nanoTime();
        BONES.values().removeIf(bones -> now - bones.lastUpdate > FORGET_AFTER_NANOS);

        state.bones = BONES.computeIfAbsent(playerId, id -> new PlayerBones());
        state.bones.lastUpdate = now;

        Quat rotation = context.getPose().getRotation();
        state.bones.rotations.computeIfAbsent(bodyPart, part -> new Quaternionf())
                .set(rotation.getX(), rotation.getY(), rotation.getZ(), rotation.getW())
                .mul(state.part.rest());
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

        // The dispatcher left the pose stack at the center of the body. Move it to the origin of the mesh and straighten the limb
        float toBlocks = PlayerMesh.PIXEL * state.scale;
        PoseStack poseStack = context.lowLevel().getPoseStack();
        poseStack.translate(state.part.origin().x * toBlocks, state.part.origin().y * toBlocks, state.part.origin().z * toBlocks);
        poseStack.mulPose(state.part.rest());

        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = context.lowLevel().getBufferSource().getBuffer(RenderType.entityTranslucent(state.texture));
        List<PlayerMesh.Joint> joints = state.part.joints();
        float[] halfTwists = new float[joints.size()];
        Quaternionf[] swings = new Quaternionf[joints.size()];
        for (int joint = 0; joint < swings.length; joint++) {
            Quaternionf toNeighbour = rotationToNeighbour(state, joints.get(joint).neighbour());
            if (toNeighbour != null) {
                halfTwists[joint] = halfTwist(toNeighbour);
                swings[joint] = swingAtJoint(toNeighbour, halfTwists[joint]);
            }
        }

        Vector3f position = new Vector3f();
        Vector3f corner = new Vector3f();
        Vector3f normal = new Vector3f();

        for (PlayerMesh.Vertex vertex : state.part.vertices()) {
            position.set(vertex.x(), vertex.y(), vertex.z());
            normal.set(vertex.nx(), vertex.ny(), vertex.nz());

            float twist = 0f;
            for (int joint = 0; joint < swings.length; joint++) {
                float weight = vertex.jointWeights()[joint];
                if (weight <= 0f || swings[joint] == null) {
                    continue;
                }

                // The whole face leans to the corner, so that it stays flat
                moveToCorner(corner.set(vertex.x(), 0f, vertex.z()), swings[joint]);
                position.add((corner.x - vertex.x()) * weight, corner.y * weight, (corner.z - vertex.z()) * weight);
                twist += halfTwists[joint] * weight;
            }
            position.rotateY(twist);
            normal.rotateY(twist);

            buffer.addVertex(pose, position.x * toBlocks, position.y * toBlocks, position.z * toBlocks)
                    .setColor(255, 255, 255, 255)
                    .setUv(vertex.u(), vertex.v())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(state.packedLight)
                    .setNormal(pose, normal.x, normal.y, normal.z);
        }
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
     * between them is on the bisector of the bend, but too close to the joint by cos(angle / 2), while the corner is
     * farther than the vertex by 1 / cos(angle / 2). So the distance from the bend axis is multiplied by 1 / cos(angle / 2)^2.
     * The neighbour does the same with the inverse rotation and ends up at the same point, so no gap can open.
     */
    static void moveToCorner(Vector3f position, Quaternionf toNeighbour) {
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

        position.set(halfway).sub(onAxis).mul(Math.min(MAX_MITER, 1f / (cos * cos))).add(onAxis);
    }

    public static final class State {
        private UUID playerId;
        private PlayerMesh.Part part;
        private PlayerAvatarPart bodyPart;
        private ResourceLocation texture;
        private PlayerBones bones;
        private float scale;
        private int packedLight;
    }
}
