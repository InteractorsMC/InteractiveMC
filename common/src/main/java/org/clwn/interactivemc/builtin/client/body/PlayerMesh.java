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
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The vanilla player model, split into one piece of geometry per {@link PlayerAvatarPart}.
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
     * The colliders of the forearm and the hand point forward at rest, but their geometry is baked hanging down.
     */
    private static final Quaternionf FORWARD_REST = new Quaternionf().rotationX((float) (Math.PI / 2));

    /**
     * Rings per arm part, which keep the arm at its width when it twists. Legs only bend, so they don't need more than one.
     */
    private static final int ARM_RINGS = 4;

    private static final Map<PlayerAvatarPart, Part> WIDE = build(false);
    private static final Map<PlayerAvatarPart, Part> SLIM = build(true);

    /**
     * @param jointWeights how much the vertex follows each joint of its part: 1 on the cut at the joint, 0 at the other end of the part
     */
    record Vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz, float[] jointWeights) {
    }

    /**
     * @param neighbour the part on the other side of the joint
     * @param y         where the joint is on the limb, which runs along Y through the origin of the part
     */
    record Joint(PlayerAvatarPart neighbour, float y) {
    }

    /**
     * @param origin the origin of the vertices relative to the center of the body, which is where the pose stack starts
     * @param rest   the rotation of the geometry when the body has identity rotation
     * @param joints where the part bends together with its neighbours, empty if it does not bend
     */
    record Part(List<Vertex> vertices, Vector3f origin, Quaternionf rest, List<Joint> joints) {
    }

    private PlayerMesh() {
    }

    static Part get(PlayerAvatarPart bodyPart, boolean slim) {
        return (slim ? SLIM : WIDE).get(bodyPart);
    }

    private static Map<PlayerAvatarPart, Part> build(boolean slim) {
        PlayerModel<?> model = new PlayerModel<>(
                LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, slim), 64, 64).bakeRoot(), slim
        );
        Map<PlayerAvatarPart, Part> parts = new EnumMap<>(PlayerAvatarPart.class);

        parts.put(PlayerAvatarPart.HEAD, new Part(whole(new Vector3f(0, 28, 0), model.head, model.hat), new Vector3f(), NO_ROTATION, List.of()));
        parts.put(PlayerAvatarPart.WAIST, new Part(whole(new Vector3f(0, 18, 0), model.body, model.jacket), new Vector3f(), NO_ROTATION, List.of()));

        // Vanilla hangs the slim arms half a pixel lower, so they are cut half a pixel lower too
        float armTop = slim ? 23.5f : 24f;
        arm(parts, PlayerAvatarPart.RIGHT_SHOULDER, PlayerAvatarPart.RIGHT_FOREARM, PlayerAvatarPart.RIGHT_WRIST, 6, armTop, model.rightArm, model.rightSleeve);
        arm(parts, PlayerAvatarPart.LEFT_SHOULDER, PlayerAvatarPart.LEFT_FOREARM, PlayerAvatarPart.LEFT_WRIST, -6, armTop, model.leftArm, model.leftSleeve);
        leg(parts, PlayerAvatarPart.RIGHT_HIP, PlayerAvatarPart.RIGHT_SHIN, 2, model.rightLeg, model.rightPants);
        leg(parts, PlayerAvatarPart.LEFT_HIP, PlayerAvatarPart.LEFT_SHIN, -2, model.leftLeg, model.leftPants);

        return parts;
    }

    /**
     * The arm goes down 12 pixels from its top: 4.5 for the upper arm, 4.5 for the forearm and 3 for the hand.
     *
     * @param top the height of the top of the arm in the model
     */
    private static void arm(Map<PlayerAvatarPart, Part> parts, PlayerAvatarPart upper, PlayerAvatarPart forearm, PlayerAvatarPart hand, float x, float top, ModelPart... modelParts) {
        Vector3f elbow = new Vector3f(x, top - 4.5f, 0);
        Vector3f wrist = new Vector3f(x, top - 9, 0);

        List<Joint> upperJoints = List.of(new Joint(forearm, 0));
        List<Joint> forearmJoints = List.of(new Joint(upper, 0), new Joint(hand, wrist.y - elbow.y));
        List<Joint> handJoints = List.of(new Joint(forearm, 0));

        parts.put(upper, new Part(slice(elbow, elbow.y, Float.POSITIVE_INFINITY, 4.5f, ARM_RINGS, upperJoints, modelParts), new Vector3f(0, -2.25f, 0), NO_ROTATION, upperJoints));
        parts.put(forearm, new Part(slice(elbow, wrist.y, elbow.y, 4.5f, ARM_RINGS, forearmJoints, modelParts), new Vector3f(0, 0, 2.25f), FORWARD_REST, forearmJoints));
        parts.put(hand, new Part(slice(wrist, Float.NEGATIVE_INFINITY, wrist.y, 3, ARM_RINGS, handJoints, modelParts), new Vector3f(0, 0, 1.5f), FORWARD_REST, handJoints));
    }

    private static void leg(Map<PlayerAvatarPart, Part> parts, PlayerAvatarPart upper, PlayerAvatarPart lower, float x, ModelPart... modelParts) {
        Vector3f knee = new Vector3f(x, 6, 0);
        List<Joint> upperJoints = List.of(new Joint(lower, 0));
        List<Joint> lowerJoints = List.of(new Joint(upper, 0));

        parts.put(upper, new Part(slice(knee, knee.y, Float.POSITIVE_INFINITY, 6, 1, upperJoints, modelParts), new Vector3f(0, -3, 0), NO_ROTATION, upperJoints));
        parts.put(lower, new Part(slice(knee, Float.NEGATIVE_INFINITY, knee.y, 6, 1, lowerJoints, modelParts), new Vector3f(0, 3, 0), NO_ROTATION, lowerJoints));
    }

    private static List<Vertex> whole(Vector3f center, ModelPart... modelParts) {
        List<Vertex> vertices = new ArrayList<>();
        for (float[] vertex : capture(modelParts)) {
            vertices.add(toVertex(vertex, center, 1, List.of()));
        }
        return vertices;
    }

    /**
     * The part of the geometry between two heights. A face crossing them is cut along its edges, with the texture
     * coordinates following, and split into rings.
     *
     * @param origin the origin of the vertices
     * @param length how far from a joint its weight goes down to 0
     */
    private static List<Vertex> slice(Vector3f origin, float bottom, float top, float length, int rings, List<Joint> joints, ModelPart... modelParts) {
        List<float[]> captured = capture(modelParts);
        List<Vertex> vertices = new ArrayList<>();

        for (int i = 0; i < captured.size(); i += 4) {
            List<float[]> quad = captured.subList(i, i + 4);

            // A box face is either flat at one height, or has two adjacent corners at its top and the other two at its bottom.
            // Start at a pair at one height to keep the winding
            int first = 0;
            while (quad.get(first)[1] != quad.get((first + 1) % 4)[1]) {
                first++;
            }

            float[] a = quad.get(first);
            float[] b = quad.get((first + 1) % 4);
            float[] c = quad.get((first + 2) % 4);
            float[] d = quad.get((first + 3) % 4);

            if (a[1] == c[1]) {
                if (a[1] >= bottom && a[1] <= top) {
                    for (float[] vertex : quad) {
                        vertices.add(toVertex(vertex, origin, length, joints));
                    }
                }
                continue;
            }

            // Along the face, 0 is the edge a-b and 1 the edge d-c
            float atBottom = (bottom - a[1]) / (d[1] - a[1]);
            float atTop = (top - a[1]) / (d[1] - a[1]);
            float from = Math.max(0f, Math.min(atBottom, atTop));
            float to = Math.min(1f, Math.max(atBottom, atTop));
            if (from >= to) {
                continue;
            }

            for (int ring = 0; ring < rings; ring++) {
                float near = from + (to - from) * ring / rings;
                float far = from + (to - from) * (ring + 1) / rings;
                vertices.add(toVertex(lerp(a, d, near), origin, length, joints));
                vertices.add(toVertex(lerp(b, c, near), origin, length, joints));
                vertices.add(toVertex(lerp(b, c, far), origin, length, joints));
                vertices.add(toVertex(lerp(a, d, far), origin, length, joints));
            }
        }
        return vertices;
    }

    /**
     * Interpolates the position and the texture coordinates. The normal is the same on a whole face.
     */
    private static float[] lerp(float[] from, float[] to, float t) {
        float[] result = from.clone();
        for (int c = 0; c < 5; c++) {
            result[c] += t * (to[c] - from[c]);
        }
        return result;
    }

    private static Vertex toVertex(float[] v, Vector3f origin, float length, List<Joint> joints) {
        float y = v[1] - origin.y;
        float[] weights = new float[joints.size()];
        for (int joint = 0; joint < weights.length; joint++) {
            weights[joint] = Math.max(0f, 1f - Math.abs(y - joints.get(joint).y()) / length);
        }
        return new Vertex(v[0] - origin.x, y, v[2] - origin.z, v[3], v[4], v[5], v[6], v[7], weights);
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