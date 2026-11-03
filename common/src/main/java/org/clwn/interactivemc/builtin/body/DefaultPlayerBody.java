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
import com.github.stephengold.joltjni.enumerate.EAxis;
import com.github.stephengold.joltjni.enumerate.EConstraintSpace;
import com.github.stephengold.joltjni.enumerate.ESwingType;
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
import java.util.concurrent.atomic.AtomicInteger;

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

    private static final AtomicInteger NEXT_COLLISION_GROUP = new AtomicInteger();

    /**
     * Parts of one ragdoll are filtered against each other by {@link DefaultPlayerRigidBody}, parts of different ragdolls always collide.
     */
    private final int collisionGroup = NEXT_COLLISION_GROUP.getAndIncrement();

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
        Vec3 wristTrackingOffset = pixels(0, 0, 1.5f);
        Vec3 wristGrabPoint = pixels(0, 0, -1.5f);

        DefaultPlayerRigidBody waist = createBodyPart(PlayerBodyPart.WAIST, origin, scale, pixels(0, 18, 0), pixels(8, 12, 4), noOffset, noOffset);
        DefaultPlayerRigidBody head = createBodyPart(PlayerBodyPart.HEAD, origin, scale, pixels(0, 28, 0), pixels(8, 8, 8), headTrackingOffset, noOffset);

        // The arm is 4.5 pixels of upper arm, 4.5 of forearm and 3 of hand
        DefaultPlayerRigidBody rightShoulder = createBodyPart(PlayerBodyPart.RIGHT_SHOULDER, origin, scale, pixels(6, 21.75f, 0), pixels(4, 4.5f, 4), noOffset, noOffset);
        DefaultPlayerRigidBody rightForearm = createBodyPart(PlayerBodyPart.RIGHT_FOREARM, origin, scale, pixels(6, 19.5f, -2.25f), pixels(4, 4, 4.5f), noOffset, noOffset);
        DefaultPlayerRigidBody rightWrist = createBodyPart(PlayerBodyPart.RIGHT_WRIST, origin, scale, pixels(6, 19.5f, -6), pixels(4, 4, 3), wristTrackingOffset, wristGrabPoint);
        DefaultPlayerRigidBody rightHip = createBodyPart(PlayerBodyPart.RIGHT_HIP, origin, scale, pixels(2, 9, 0), pixels(4, 6, 4), noOffset, noOffset);
        DefaultPlayerRigidBody rightShin = createBodyPart(PlayerBodyPart.RIGHT_SHIN, origin, scale, pixels(2, 3, 0), pixels(4, 6, 4), noOffset, noOffset);

        DefaultPlayerRigidBody leftShoulder = createBodyPart(PlayerBodyPart.LEFT_SHOULDER, origin, scale, pixels(-6, 21.75f, 0), pixels(4, 4.5f, 4), noOffset, noOffset);
        DefaultPlayerRigidBody leftForearm = createBodyPart(PlayerBodyPart.LEFT_FOREARM, origin, scale, pixels(-6, 19.5f, -2.25f), pixels(4, 4, 4.5f), noOffset, noOffset);
        DefaultPlayerRigidBody leftWrist = createBodyPart(PlayerBodyPart.LEFT_WRIST, origin, scale, pixels(-6, 19.5f, -6), pixels(4, 4, 3), wristTrackingOffset, wristGrabPoint);
        DefaultPlayerRigidBody leftHip = createBodyPart(PlayerBodyPart.LEFT_HIP, origin, scale, pixels(-2, 9, 0), pixels(4, 6, 4), noOffset, noOffset);
        DefaultPlayerRigidBody leftShin = createBodyPart(PlayerBodyPart.LEFT_SHIN, origin, scale, pixels(-2, 3, 0), pixels(4, 6, 4), noOffset, noOffset);

        Vec3 up = new Vec3(0f, 1f, 0f);
        Vec3 down = new Vec3(0f, -1f, 0f);
        Vec3 forward = new Vec3(0f, 0f, -1f);
        Vec3 right = new Vec3(1f, 0f, 0f);

        float quarterTurn = (float) (Math.PI / 2);

        // The swing range of a shoulder is centered 30 degrees forward of straight out to the side
        float shoulderCos = (float) Math.cos(Math.PI / 6);
        float shoulderSin = (float) Math.sin(Math.PI / 6);
        float shoulderCone = 2f;

        createSwingTwistJoint(waist, head, origin, scale, pixels(0, 24, 0), up, up, right, 1f, 0.75f, 1.4f);

        // The shoulder joint is a pixel under the top of the arm, so that the upper arm keeps most of its length
        createSwingTwistJoint(waist, rightShoulder, origin, scale, pixels(5, 23, 0), new Vec3(shoulderCos, 0f, -shoulderSin), down, new Vec3(shoulderSin, 0f, shoulderCos), shoulderCone, shoulderCone, quarterTurn);
        createElbowJoint(rightShoulder, rightForearm, origin, scale, pixels(6, 19.5f, 0), forward, right);
        createWristJoint(rightForearm, rightWrist, origin, scale, pixels(6, 19.5f, -4.5f), forward, right, true);
        // Positive twist turns the front of the leg to +X, positive swing around Y lifts it forward, positive swing around Z moves it to +X
        createSixDofJoint(waist, rightHip, origin, scale, pixels(2, 12, 0), down, right, -0.7f, 0.8f, -0.45f, 2.1f, -0.5f, 0.8f);
        createKneeJoint(rightHip, rightShin, origin, scale, pixels(2, 6, 0));

        createSwingTwistJoint(waist, leftShoulder, origin, scale, pixels(-5, 23, 0), new Vec3(-shoulderCos, 0f, -shoulderSin), down, new Vec3(shoulderSin, 0f, -shoulderCos), shoulderCone, shoulderCone, quarterTurn);
        createElbowJoint(leftShoulder, leftForearm, origin, scale, pixels(-6, 19.5f, 0), forward, right);
        createWristJoint(leftForearm, leftWrist, origin, scale, pixels(-6, 19.5f, -4.5f), forward, right, false);
        createSixDofJoint(waist, leftHip, origin, scale, pixels(-2, 12, 0), down, right, -0.8f, 0.7f, -0.45f, 2.1f, -0.8f, 0.5f);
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
                rigidBody -> rigidBody.init(player, bodyPart, scaledSize, collisionGroup, scaledTrackingOffset, scaledGrabPoint)
        );

        bodyParts.put(bodyPart, body);
        return body;
    }

    private void createSwingTwistJoint(
            Body parent, Body child, RVec3Arg origin, float scale,
            Vec3Arg pivot, Vec3Arg parentTwistAxis, Vec3Arg childTwistAxis, Vec3Arg planeAxis,
            float normalHalfCone, float planeHalfCone, float maxTwist
    ) {
        RVec3 position = Op.plus(origin, Op.star(scale, pivot));

        world.getConstraintManager().createConstraint(parent, child, ConstraintType.SWING_TWIST, settings -> {
            settings.setSpace(EConstraintSpace.WorldSpace);
            settings.setPosition1(position);
            settings.setPosition2(position);
            settings.setTwistAxis1(parentTwistAxis);
            settings.setTwistAxis2(childTwistAxis);
            settings.setPlaneAxis1(planeAxis);
            settings.setPlaneAxis2(planeAxis);
            settings.setNormalHalfConeAngle(normalHalfCone);
            settings.setPlaneHalfConeAngle(planeHalfCone);
            settings.setTwistMinAngle(-maxTwist);
            settings.setTwistMaxAngle(maxTwist);
        });
    }

    /**
     * A real elbow only bends and lets the forearm roll, so a forearm going to the side turns the upper arm with it.
     * The forearm points forward when this joint is created, which is the middle of the range.
     */
    private void createElbowJoint(Body shoulder, Body forearm, RVec3Arg origin, float scale, Vec3Arg pivot, Vec3Arg forearmAxis, Vec3Arg bendAxis) {
        // From a straight arm (-90 degrees) to 55 degrees above the forearm pointing forward
        createSixDofJoint(shoulder, forearm, origin, scale, pivot, forearmAxis, bendAxis, -1.4f, 1.4f, (float) (-Math.PI / 2), 0.96f, -0.09f, 0.09f);
    }

    /**
     * The hand is held like the controller: the palm faces the body and the thumb is up. So the hand bends towards the
     * palm or the back around the vertical axis, and towards the thumb or the little finger around the side axis.
     * The forearm takes the roll, so the wrist barely twists.
     */
    private void createWristJoint(Body forearm, Body wrist, RVec3Arg origin, float scale, Vec3Arg pivot, Vec3Arg handAxis, Vec3Arg sideAxis, boolean rightHand) {
        // 80 degrees towards the palm and 70 towards the back. Positive swing around Z (down) turns the fingers to +X, where the back of the right hand is
        float minBend = rightHand ? -1.4f : -1.2f;
        float maxBend = rightHand ? 1.2f : 1.4f;
        // 35 degrees towards the little finger and 20 towards the thumb, which is up
        createSixDofJoint(forearm, wrist, origin, scale, pivot, handAxis, sideAxis, -0.2f, 0.2f, -0.6f, 0.35f, minBend, maxBend);
    }

    /**
     * A joint with asymmetric limits: the twist is around X and the swing around Y and Z, where Z is X cross Y.
     */
    private void createSixDofJoint(
            Body parent, Body child, RVec3Arg origin, float scale,
            Vec3Arg pivot, Vec3Arg axisX, Vec3Arg axisY,
            float minTwist, float maxTwist, float minSwingY, float maxSwingY, float minSwingZ, float maxSwingZ
    ) {
        RVec3 position = Op.plus(origin, Op.star(scale, pivot));

        world.getConstraintManager().createConstraint(parent, child, ConstraintType.SIX_DOF, settings -> {
            settings.setSpace(EConstraintSpace.WorldSpace);
            settings.setPosition1(position);
            settings.setPosition2(position);
            settings.setAxisX1(axisX);
            settings.setAxisX2(axisX);
            settings.setAxisY1(axisY);
            settings.setAxisY2(axisY);
            settings.setSwingType(ESwingType.Pyramid);
            settings.makeFixedAxis(EAxis.TranslationX);
            settings.makeFixedAxis(EAxis.TranslationY);
            settings.makeFixedAxis(EAxis.TranslationZ);
            settings.setLimitedAxis(EAxis.RotationX, minTwist, maxTwist);
            settings.setLimitedAxis(EAxis.RotationY, minSwingY, maxSwingY);
            settings.setLimitedAxis(EAxis.RotationZ, minSwingZ, maxSwingZ);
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
