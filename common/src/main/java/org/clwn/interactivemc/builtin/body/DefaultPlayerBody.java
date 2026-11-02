/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.RVec3;
import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.enumerate.EConstraintSpace;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.builtin.registry.BodyRegistry;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.RemovalReason;
import org.clwn.interactivity.api.physics.constraint.ConstraintType;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.util.math.Conversions;

import java.util.EnumMap;

/**
 * Ragdoll of a player: every {@link PlayerBodyPart} is a body connected to its parent with a constraint.
 * <p>
 * The rest pose faces -Z with the arms hanging down and the forearms pointing forward, all bodies have identity rotation.
 */
// todo: refactor; ai were involved into this class and made some mess imo
public class DefaultPlayerBody implements PlayerBody {
    /**
     * The vanilla player model is 32 pixels tall.
     */
    private static final float PIXEL = 1.8f / 32f;

    private final Player player;
    private final ServerPhysicsWorld world;

    private float playerScale;

    private final EnumMap<PlayerBodyPart, DefaultPlayerRigidBody> bodyParts = new EnumMap<>(PlayerBodyPart.class);

    public DefaultPlayerBody(Player player, float playerScale) {
        if (!(InteractivityAPI.getInstance().getPhysicsPipeline().getPhysicsWorld(player.level()) instanceof ServerPhysicsWorld serverWorld)) {
            throw new IllegalArgumentException("Player body can be created only in a server physics world");
        }

        this.player = player;
        this.world = serverWorld;
        this.playerScale = playerScale;

        spawnRagdoll(playerScale);
    }

    private void spawnRagdoll(float scale) {
        // todo: slim arms
        RVec3 origin = Conversions.toJolt(player.position());
        Vec3 noOffset = new Vec3();

        // Tracking positions are at the eyes and at the hand tips
        Vec3 headTrackingOffset = new Vec3(0f, 0.035f, 0.1f);
        Vec3 forearmTrackingOffset = pixels(0, 0, 3);
        Vec3 forearmGrabPoint = pixels(0, 0, -3);

        DefaultPlayerRigidBody waist = createBodyPart(PlayerBodyPart.WAIST, origin, scale, pixels(0, 18, 0), pixels(8, 12, 4), noOffset, noOffset);
        DefaultPlayerRigidBody head = createBodyPart(PlayerBodyPart.HEAD, origin, scale, pixels(0, 28, 0), pixels(8, 8, 8), headTrackingOffset, noOffset);

        DefaultPlayerRigidBody rightShoulder = createBodyPart(PlayerBodyPart.RIGHT_SHOULDER, origin, scale, pixels(6, 21, 0), pixels(4, 6, 4), noOffset, noOffset);
        DefaultPlayerRigidBody rightForearm = createBodyPart(PlayerBodyPart.RIGHT_FOREARM, origin, scale, pixels(6, 18, -3), pixels(4, 4, 6), forearmTrackingOffset, forearmGrabPoint);
        DefaultPlayerRigidBody rightHip = createBodyPart(PlayerBodyPart.RIGHT_HIP, origin, scale, pixels(2, 9, 0), pixels(4, 6, 4), noOffset, noOffset);
        DefaultPlayerRigidBody rightShin = createBodyPart(PlayerBodyPart.RIGHT_SHIN, origin, scale, pixels(2, 3, 0), pixels(4, 6, 4), noOffset, noOffset);

        DefaultPlayerRigidBody leftShoulder = createBodyPart(PlayerBodyPart.LEFT_SHOULDER, origin, scale, pixels(-6, 21, 0), pixels(4, 6, 4), noOffset, noOffset);
        DefaultPlayerRigidBody leftForearm = createBodyPart(PlayerBodyPart.LEFT_FOREARM, origin, scale, pixels(-6, 18, -3), pixels(4, 4, 6), forearmTrackingOffset, forearmGrabPoint);
        DefaultPlayerRigidBody leftHip = createBodyPart(PlayerBodyPart.LEFT_HIP, origin, scale, pixels(-2, 9, 0), pixels(4, 6, 4), noOffset, noOffset);
        DefaultPlayerRigidBody leftShin = createBodyPart(PlayerBodyPart.LEFT_SHIN, origin, scale, pixels(-2, 3, 0), pixels(4, 6, 4), noOffset, noOffset);

        Vec3 up = new Vec3(0f, 1f, 0f);
        Vec3 down = new Vec3(0f, -1f, 0f);
        Vec3 forward = new Vec3(0f, 0f, -1f);
        Vec3 right = new Vec3(1f, 0f, 0f);

        float quarterTurn = (float) (Math.PI / 2);

        createSwingTwistJoint(waist, head, origin, scale, pixels(0, 24, 0), up, right, 1f, 1f, 1.4f);

        createSwingTwistJoint(waist, rightShoulder, origin, scale, pixels(6, 23, 0), down, right, 2.6f, 2.6f, quarterTurn);
        createSwingTwistJoint(rightShoulder, rightForearm, origin, scale, pixels(6, 18, 0), forward, up, quarterTurn, quarterTurn, quarterTurn);
        createSwingTwistJoint(waist, rightHip, origin, scale, pixels(2, 12, 0), down, right, 0.8f, 1.75f, 0.8f);
        createKneeJoint(rightHip, rightShin, origin, scale, pixels(2, 6, 0));

        createSwingTwistJoint(waist, leftShoulder, origin, scale, pixels(-6, 23, 0), down, right, 2.6f, 2.6f, quarterTurn);
        createSwingTwistJoint(leftShoulder, leftForearm, origin, scale, pixels(-6, 18, 0), forward, up, quarterTurn, quarterTurn, quarterTurn);
        createSwingTwistJoint(waist, leftHip, origin, scale, pixels(-2, 12, 0), down, right, 0.8f, 1.75f, 0.8f);
        createKneeJoint(leftHip, leftShin, origin, scale, pixels(-2, 6, 0));
    }

    private static Vec3 pixels(float x, float y, float z) {
        return new Vec3(x * PIXEL, y * PIXEL, z * PIXEL);
    }

    private DefaultPlayerRigidBody createBodyPart(
            PlayerBodyPart bodyPart, RVec3Arg origin, float scale,
            Vec3Arg center, Vec3Arg size, Vec3Arg trackingOffset, Vec3Arg grabPoint
    ) {
        Vec3 scaledSize = Op.star(scale, size);
        Vec3 scaledTrackingOffset = Op.star(scale, trackingOffset);
        Vec3 scaledGrabPoint = Op.star(scale, grabPoint);

        DefaultPlayerRigidBody body = world.getBodyManager().spawnBody(
                BodyRegistry.DEFAULT_PLAYER_BODY,
                Op.plus(origin, Op.star(scale, center)),
                new Quat(),
                rigidBody -> rigidBody.init(player, bodyPart, scaledSize, bodyPart.ordinal(), scaledTrackingOffset, scaledGrabPoint)
        );

        bodyParts.put(bodyPart, body);
        return body;
    }

    private void createSwingTwistJoint(
            Body parent, Body child, RVec3Arg origin, float scale,
            Vec3Arg pivot, Vec3Arg twistAxis, Vec3Arg planeAxis,
            float normalHalfCone, float planeHalfCone, float maxTwist
    ) {
        RVec3 position = Op.plus(origin, Op.star(scale, pivot));

        world.getConstraintManager().createConstraint(parent, child, ConstraintType.SWING_TWIST, settings -> {
            settings.setSpace(EConstraintSpace.WorldSpace);
            settings.setPosition1(position);
            settings.setPosition2(position);
            settings.setTwistAxis1(twistAxis);
            settings.setTwistAxis2(twistAxis);
            settings.setPlaneAxis1(planeAxis);
            settings.setPlaneAxis2(planeAxis);
            settings.setNormalHalfConeAngle(normalHalfCone);
            settings.setPlaneHalfConeAngle(planeHalfCone);
            settings.setTwistMinAngle(-maxTwist);
            settings.setTwistMaxAngle(maxTwist);
        });
    }

    private void createKneeJoint(Body hip, Body shin, RVec3Arg origin, float scale, Vec3Arg pivot) {
        RVec3 position = Op.plus(origin, Op.star(scale, pivot));

        world.getConstraintManager().createConstraint(hip, shin, ConstraintType.HINGE, settings -> {
            settings.setSpace(EConstraintSpace.WorldSpace);
            settings.setPoint1(position);
            settings.setPoint2(position);
            settings.setHingeAxis1(1f, 0f, 0f);
            settings.setHingeAxis2(1f, 0f, 0f);
            settings.setNormalAxis1(0f, -1f, 0f);
            settings.setNormalAxis2(0f, -1f, 0f);
            // Negative angles move the shin backwards
            settings.setLimitsMin(-2.4f);
            settings.setLimitsMax(0f);
        });
    }

    @Override
    public Body getBodyPart(PlayerBodyPart bodyPart) {
        return bodyParts.get(bodyPart);
    }

    @Override
    public RVec3Arg getBodyPartGrabPoint(PlayerBodyPart bodyPart) {
        DefaultPlayerRigidBody body = bodyParts.get(bodyPart);

        return Op.plus(
                Conversions.toJolt(body.getPosition()),
                Op.star(Conversions.toJolt(body.getRotation()), body.getGrabPoint())
        );
    }

    @Override
    public void applyTrackingData(VRPose vrPose) {
        if (vrPose.getPlayerScale() != this.playerScale) {
            resize(vrPose.getPlayerScale());
            world.execute(() -> applyTrackingData(vrPose));
            return;
        }

        // todo: every missing body part tracker should have fallback value
        // Body parts without data have no target, so they just follow their joints
        bodyParts.forEach((bodyPart, body) -> body.setTrackingTarget(vrPose.getBodyPartData(bodyPart)));
    }

    private void resize(float newScale) {
        this.playerScale = newScale;
        world.execute(() -> {
            remove();
            spawnRagdoll(newScale);
        });
    }

    @Override
    public void remove() {
        // Constraints are removed together with their bodies
        bodyParts.values().forEach(body -> world.getBodyManager().removeBody(body, RemovalReason.DISCARD));
        bodyParts.clear();
    }
}
