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
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The vanilla player model, split into one piece of geometry per {@link PlayerBodyPart}.
 * <p>
 * Everything is in model pixels. Vertices are relative to the joint of their part, with the limb hanging straight down.
 */
// todo: I don't like this bullshit
final class PlayerMesh {
    /**
     * The vanilla player model is 32 pixels tall.
     */
    static final float PIXEL = 1.8f / 32f;

    private static final Quaternionf NO_ROTATION = new Quaternionf();
    /**
     * The forearm collider points forward at rest, but its geometry is baked hanging down.
     */
    private static final Quaternionf FOREARM_REST = new Quaternionf().rotationX((float) (Math.PI / 2));

    private static final Map<PlayerBodyPart, Part> WIDE = build(false);
    private static final Map<PlayerBodyPart, Part> SLIM = build(true);

    /**
     * @param onJoint whether the vertex is on the cut between this part and its neighbour
     */
    record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz, boolean onJoint) {
    }

    /**
     * @param joint     the joint relative to the center of the body, which is where the pose stack starts
     * @param rest      the rotation of the geometry when the body has identity rotation
     * @param neighbour the part on the other side of the joint, {@code null} if the part does not bend
     */
    record Part(List<Vertex> vertices, Vector3f joint, Quaternionf rest, @Nullable PlayerBodyPart neighbour) {
    }

    private PlayerMesh() {
    }

    static Part get(PlayerBodyPart bodyPart, boolean slim) {
        return (slim ? SLIM : WIDE).get(bodyPart);
    }

    private static Map<PlayerBodyPart, Part> build(boolean slim) {
        PlayerModel<?> model = new PlayerModel<>(
                LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, slim), 64, 64).bakeRoot(), slim
        );
        Map<PlayerBodyPart, Part> parts = new EnumMap<>(PlayerBodyPart.class);

        parts.put(PlayerBodyPart.HEAD, new Part(whole(new Vector3f(0, 28, 0), model.head, model.hat), new Vector3f(), NO_ROTATION, null));
        parts.put(PlayerBodyPart.WAIST, new Part(whole(new Vector3f(0, 18, 0), model.body, model.jacket), new Vector3f(), NO_ROTATION, null));

        arm(parts, PlayerBodyPart.RIGHT_SHOULDER, PlayerBodyPart.RIGHT_FOREARM, 6, model.rightArm, model.rightSleeve);
        arm(parts, PlayerBodyPart.LEFT_SHOULDER, PlayerBodyPart.LEFT_FOREARM, -6, model.leftArm, model.leftSleeve);
        leg(parts, PlayerBodyPart.RIGHT_HIP, PlayerBodyPart.RIGHT_SHIN, 2, model.rightLeg, model.rightPants);
        leg(parts, PlayerBodyPart.LEFT_HIP, PlayerBodyPart.LEFT_SHIN, -2, model.leftLeg, model.leftPants);

        return parts;
    }

    private static void arm(Map<PlayerBodyPart, Part> parts, PlayerBodyPart upper, PlayerBodyPart lower, float x, ModelPart... modelParts) {
        Vector3f elbow = new Vector3f(x, 18, 0);
        parts.put(upper, new Part(half(elbow, true, modelParts), new Vector3f(0, -3, 0), NO_ROTATION, lower));
        parts.put(lower, new Part(half(elbow, false, modelParts), new Vector3f(0, 0, 3), FOREARM_REST, upper));
    }

    private static void leg(Map<PlayerBodyPart, Part> parts, PlayerBodyPart upper, PlayerBodyPart lower, float x, ModelPart... modelParts) {
        Vector3f knee = new Vector3f(x, 6, 0);
        parts.put(upper, new Part(half(knee, true, modelParts), new Vector3f(0, -3, 0), NO_ROTATION, lower));
        parts.put(lower, new Part(half(knee, false, modelParts), new Vector3f(0, 3, 0), NO_ROTATION, upper));
    }

    private static List<Vertex> whole(Vector3f center, ModelPart... modelParts) {
        List<Vertex> vertices = new ArrayList<>();
        for (float[] vertex : capture(modelParts)) {
            vertices.add(toVertex(vertex, center, false));
        }
        return vertices;
    }

    /**
     * The part of the geometry above or below the joint. A face crossing the joint is cut by moving its vertices on the
     * wrong side along their edge, with the texture coordinates following them.
     */
    private static List<Vertex> half(Vector3f joint, boolean above, ModelPart... modelParts) {
        List<float[]> captured = capture(modelParts);
        List<Vertex> vertices = new ArrayList<>();

        for (int i = 0; i < captured.size(); i += 4) {
            List<float[]> quad = captured.subList(i, i + 4);
            if (quad.stream().noneMatch(vertex -> isKept(vertex, joint.y, above))) {
                continue;
            }

            for (int corner = 0; corner < 4; corner++) {
                float[] vertex = quad.get(corner);
                if (isKept(vertex, joint.y, above)) {
                    vertices.add(toVertex(vertex, joint, false));
                    continue;
                }

                // On a box face exactly one of the two adjacent corners is on the kept side
                float[] next = quad.get((corner + 1) % 4);
                float[] kept = isKept(next, joint.y, above) ? next : quad.get((corner + 3) % 4);
                float t = (joint.y - vertex[1]) / (kept[1] - vertex[1]);

                float[] cut = vertex.clone();
                for (int c = 0; c < 5; c++) {
                    cut[c] += t * (kept[c] - vertex[c]);
                }
                vertices.add(toVertex(cut, joint, true));
            }
        }
        return vertices;
    }

    private static boolean isKept(float[] vertex, float jointY, boolean above) {
        return above ? vertex[1] >= jointY : vertex[1] <= jointY;
    }

    private static Vertex toVertex(float[] v, Vector3f origin, boolean onJoint) {
        return new Vertex(v[0] - origin.x, v[1] - origin.y, v[2] - origin.z, v[3], v[4], v[5], v[6], v[7], onJoint);
    }

    /**
     * Lets the vanilla parts draw themselves into a list instead of a buffer, since their cubes are private.
     */
    private static List<float[]> capture(ModelPart... modelParts) {
        List<float[]> vertices = new ArrayList<>();
        VertexConsumer consumer = new VertexConsumer() {
            @Override
            public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
                // Vanilla model space has Y pointing down from the neck and X mirrored, compared to the body space
                vertices.add(new float[]{-x * 16f, 24f - y * 16f, z * 16f, u, v, -nx, -ny, nz});
            }

            @Override
            public VertexConsumer addVertex(float x, float y, float z) {
                throw new UnsupportedOperationException();
            }

            @Override
            public VertexConsumer setColor(int r, int g, int b, int a) {
                return this;
            }

            @Override
            public VertexConsumer setUv(float u, float v) {
                return this;
            }

            @Override
            public VertexConsumer setUv1(int u, int v) {
                return this;
            }

            @Override
            public VertexConsumer setUv2(int u, int v) {
                return this;
            }

            @Override
            public VertexConsumer setNormal(float x, float y, float z) {
                return this;
            }
        };

        for (ModelPart modelPart : modelParts) {
            modelPart.render(new PoseStack(), consumer, 0, 0);
        }
        return vertices;
    }
}
