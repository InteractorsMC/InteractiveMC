/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EAxis;
import com.github.stephengold.joltjni.enumerate.EConstraintSpace;
import com.github.stephengold.joltjni.enumerate.EMotorState;
import com.github.stephengold.joltjni.enumerate.ESwingType;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatar;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRBodyPartDataImpl;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.builtin.registry.BodyRegistry;
import org.clwn.interactivemc.core.util.PlayerMath;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.RemovalReason;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.physics.constraint.ConstraintType;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.util.math.Conversions;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Ragdoll of a player: every {@link PlayerAvatarPart} is a body connected to its parent with a constraint.
 * <p>
 * The rest pose faces -Z with the arms hanging down and the forearms pointing forward, all bodies have identity rotation.
 */
// todo: refactor; ai were involved into this class and made some mess imo
//  if you're using this code as reference, keep in mind that this will be highly refactored in next versions
public class DefaultPlayerAvatar implements PlayerAvatar<DefaultPlayerAvatarBody> {
    /**
     * The vanilla player model is 32 pixels tall.
     */
    private static final float PIXEL = 1.8f / 32f;

    /**
     * Friction of the arm joints in N m at scale 1, which plays the muscles holding the arm. The hand is held by its
     * tracker, so without it gravity swings the forearm around the wrist and the upper arm around the shoulder until the
     * elbow hangs as low as it can. Each value is a bit more than gravity can make on that joint, so the arm stays where
     * the hand moved it, while the tracked hand still moves it easily.
     */
    private static final float SHOULDER_FRICTION = 10f;
    private static final float ELBOW_FRICTION = 8f;
    private static final float WRIST_FRICTION = 3f;

    private static final float ELBOW_MIN_BEND = (float) (-Math.PI / 2);
    private static final float ELBOW_MAX_BEND = 0.96f;

    private static final AtomicInteger NEXT_COLLISION_GROUP = new AtomicInteger();

    /**
     * Parts of one ragdoll are filtered against each other by {@link DefaultPlayerAvatarBody}, parts of different ragdolls always collide.
     */
    private final int collisionGroup = NEXT_COLLISION_GROUP.getAndIncrement();

    private final Player player;
    private final ServerPhysicsWorld world;

    private float playerScale;

    private final EnumMap<PlayerAvatarPart, DefaultPlayerAvatarBody> bodyParts = new EnumMap<>(PlayerAvatarPart.class);
    private final List<WristDrive> wristDrives = new ArrayList<>();

    public DefaultPlayerAvatar(Player player, float playerScale) {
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

        Vec3 wristTrackingOffset = pixels(0, 0, 1.5f);
        Vec3 rightWristGrabPoint = pixels(-2, 0, 0);
        Vec3 leftWristGrabPoint = pixels(2, 0, 0);
        Vec3 waistTrackingOffset = pixels(0, 6, 0);
        Vec3 shoulderTrackingOffset = pixels(0, 2.25f, 0);
        Vec3 hipTrackingOffset = pixels(0, 3, 0);
        Vec3 shinTrackingOffset = pixels(0, 3, 0);

        DefaultPlayerAvatarBody waist = createBodyPart(PlayerAvatarPart.WAIST, origin, scale, pixels(0, 18, 0), pixels(8, 12, 4), waistTrackingOffset, noOffset);
        DefaultPlayerAvatarBody head = createBodyPart(PlayerAvatarPart.HEAD, origin, scale, pixels(0, 28, 0), pixels(8, 8, 8), noOffset, noOffset);

        // The arm is 4.5 pixels of upper arm, 4.5 of forearm and 3 of hand
        DefaultPlayerAvatarBody rightShoulder = createBodyPart(PlayerAvatarPart.RIGHT_SHOULDER, origin, scale, pixels(6, 21.75f, 0), pixels(4, 4.5f, 4), shoulderTrackingOffset, noOffset);
        DefaultPlayerAvatarBody rightForearm = createBodyPart(PlayerAvatarPart.RIGHT_FOREARM, origin, scale, pixels(6, 19.5f, -2.25f), pixels(4, 4, 4.5f), noOffset, noOffset);
        DefaultPlayerAvatarBody rightWrist = createBodyPart(PlayerAvatarPart.RIGHT_WRIST, origin, scale, pixels(6, 19.5f, -6), pixels(4, 4, 3), wristTrackingOffset, rightWristGrabPoint);
        DefaultPlayerAvatarBody rightHip = createBodyPart(PlayerAvatarPart.RIGHT_HIP, origin, scale, pixels(2, 9, 0), pixels(4, 6, 4), hipTrackingOffset, noOffset);
        DefaultPlayerAvatarBody rightShin = createBodyPart(PlayerAvatarPart.RIGHT_SHIN, origin, scale, pixels(2, 3, 0), pixels(4, 6, 4), shinTrackingOffset, noOffset);

        DefaultPlayerAvatarBody leftShoulder = createBodyPart(PlayerAvatarPart.LEFT_SHOULDER, origin, scale, pixels(-6, 21.75f, 0), pixels(4, 4.5f, 4), shoulderTrackingOffset, noOffset);
        DefaultPlayerAvatarBody leftForearm = createBodyPart(PlayerAvatarPart.LEFT_FOREARM, origin, scale, pixels(-6, 19.5f, -2.25f), pixels(4, 4, 4.5f), noOffset, noOffset);
        DefaultPlayerAvatarBody leftWrist = createBodyPart(PlayerAvatarPart.LEFT_WRIST, origin, scale, pixels(-6, 19.5f, -6), pixels(4, 4, 3), wristTrackingOffset, leftWristGrabPoint);
        DefaultPlayerAvatarBody leftHip = createBodyPart(PlayerAvatarPart.LEFT_HIP, origin, scale, pixels(-2, 9, 0), pixels(4, 6, 4), hipTrackingOffset, noOffset);
        DefaultPlayerAvatarBody leftShin = createBodyPart(PlayerAvatarPart.LEFT_SHIN, origin, scale, pixels(-2, 3, 0), pixels(4, 6, 4), shinTrackingOffset, noOffset);

        Vec3 up = new Vec3(0f, 1f, 0f);
        Vec3 down = new Vec3(0f, -1f, 0f);
        Vec3 forward = new Vec3(0f, 0f, -1f);
        Vec3 right = new Vec3(1f, 0f, 0f);

        // The swing range of a shoulder is centered 30 degrees forward of straight out to the side
        float shoulderCos = (float) Math.cos(Math.PI / 6);
        float shoulderSin = (float) Math.sin(Math.PI / 6);

        createSwingTwistJoint(waist, head, origin, scale, pixels(0, 24, 0), up, up, right, 1f, 0.75f, 1.4f, 0f);

        // The shoulder joint is a pixel under the top of the arm, so that the upper arm keeps most of its length
        ArmIk.MotorJoint rightShoulderJoint = createShoulderJoint(waist, rightShoulder, origin, scale, pixels(5, 23, 0), new Vec3(shoulderCos, 0f, -shoulderSin), down, new Vec3(shoulderSin, 0f, shoulderCos));
        ArmIk.MotorJoint rightElbowJoint = createElbowJoint(rightShoulder, rightForearm, origin, scale, pixels(6, 19.5f, 0), forward, right);
        createWristJoint(rightForearm, rightWrist, origin, scale, pixels(6, 19.5f, -4.5f), forward, right, true);
        // Positive twist turns the front of the leg to +X, positive swing around Y lifts it forward, positive swing around Z moves it to +X
        createSixDofJoint(waist, rightHip, origin, scale, pixels(2, 12, 0), down, right, -0.7f, 0.8f, -0.45f, 2.1f, -0.5f, 0.8f, 0f, null);
        createKneeJoint(rightHip, rightShin, origin, scale, pixels(2, 6, 0));

        ArmIk.MotorJoint leftShoulderJoint = createShoulderJoint(waist, leftShoulder, origin, scale, pixels(-5, 23, 0), new Vec3(-shoulderCos, 0f, -shoulderSin), down, new Vec3(shoulderSin, 0f, -shoulderCos));
        ArmIk.MotorJoint leftElbowJoint = createElbowJoint(leftShoulder, leftForearm, origin, scale, pixels(-6, 19.5f, 0), forward, right);
        createWristJoint(leftForearm, leftWrist, origin, scale, pixels(-6, 19.5f, -4.5f), forward, right, false);
        createSixDofJoint(waist, leftHip, origin, scale, pixels(-2, 12, 0), down, right, -0.8f, 0.7f, -0.45f, 2.1f, -0.8f, 0.5f, 0f, null);
        createKneeJoint(leftHip, leftShin, origin, scale, pixels(-2, 6, 0));

        ArmIk armIk = new ArmIk(waist, List.of(
                new ArmIk.Arm(
                        1, rightShoulder, rightWrist, rightShoulderJoint, rightElbowJoint,
                        restPoint(scale, 5, 23, 0), restPoint(scale, 6, 19.5f, 0), restPoint(scale, 6, 19.5f, -4.5f),
                        restPoint(scale, 6, 21.75f, 0), restPoint(scale, 6, 19.5f, -6), ELBOW_MIN_BEND, ELBOW_MAX_BEND
                ),
                new ArmIk.Arm(
                        -1, leftShoulder, leftWrist, leftShoulderJoint, leftElbowJoint,
                        restPoint(scale, -5, 23, 0), restPoint(scale, -6, 19.5f, 0), restPoint(scale, -6, 19.5f, -4.5f),
                        restPoint(scale, -6, 21.75f, 0), restPoint(scale, -6, 19.5f, -6), ELBOW_MIN_BEND, ELBOW_MAX_BEND
                )
        ));
        waist.setIkSolver(armIk::solve);

        createHandDrive(rightWrist, origin, scale, pixels(6, 19.5f, -6));
        createHandDrive(leftWrist, origin, scale, pixels(-6, 19.5f, -6));
    }

    private void createHandDrive(DefaultPlayerAvatarBody hand, RVec3Arg origin, float scale, Vec3Arg center) {
        WristDrive wristDrive = new WristDrive(world, hand, Op.plus(origin, Op.star(scale, center)), scale);
        hand.setWristDrive(wristDrive);
        wristDrives.add(wristDrive);
    }

    private static Vec3 pixels(float x, float y, float z) {
        return new Vec3(x * PIXEL, y * PIXEL, z * PIXEL);
    }

    private static Vector3f restPoint(float scale, float x, float y, float z) {
        return new Vector3f(x, y, z).mul(PIXEL * scale);
    }

    private DefaultPlayerAvatarBody createBodyPart(
            PlayerAvatarPart bodyPart, RVec3Arg origin, float scale,
            Vec3Arg center, Vec3Arg size, Vec3Arg trackingOffset, Vec3Arg grabPoint
    ) {
        Vec3 scaledSize = Op.star(scale, size);
        Vec3 scaledTrackingOffset = Op.star(scale, trackingOffset);
        Vec3 scaledGrabPoint = Op.star(scale, grabPoint);

        DefaultPlayerAvatarBody body = world.getBodyManager().spawnBody(
                BodyRegistry.DEFAULT_PLAYER_BODY,
                Op.plus(origin, Op.star(scale, center)),
                new Quat(),
                rigidBody -> rigidBody.init(player, bodyPart, scaledSize, collisionGroup, scaledTrackingOffset, scaledGrabPoint, scale)
        );

        bodyParts.put(bodyPart, body);
        return body;
    }

    private ArmIk.MotorJoint createShoulderJoint(Body waist, Body shoulder, RVec3Arg origin, float scale, Vec3Arg pivot, Vec3Arg coneAxis, Vec3Arg armAxis, Vec3Arg planeAxis) {
        RVec3 position = Op.plus(origin, Op.star(scale, pivot));
        float px = PIXEL * scale;
        ArmIk.MotorJoint motorJoint = new ArmIk.MotorJoint(
                Conversions.toJoml(coneAxis), Conversions.toJoml(planeAxis), Conversions.toJoml(armAxis), Conversions.toJoml(planeAxis)
        );

        Constraint<SixDofConstraint> constraint = world.getConstraintManager().createConstraint(waist, shoulder, ConstraintType.SIX_DOF, settings -> {
            settings.setSpace(EConstraintSpace.WorldSpace);
            settings.setPosition1(position);
            settings.setPosition2(position);
            settings.setAxisX1(coneAxis);
            settings.setAxisX2(armAxis);
            settings.setAxisY1(planeAxis);
            settings.setAxisY2(planeAxis);
            settings.setSwingType(ESwingType.Cone);
            settings.setLimitedAxis(EAxis.TranslationX, -0.2f * px, 0.2f * px);
            settings.setLimitedAxis(EAxis.TranslationY, -0.5f * px, -0.5f * px);
            settings.setLimitedAxis(EAxis.TranslationZ, -3f * px, 0.5f * px);
            // The arm turns with the hand (see ArmIk), which needs more than a quarter turn when the hand is rolled inwards
            settings.setLimitedAxis(EAxis.RotationX, -2.4f, 2.4f);
            settings.setLimitedAxis(EAxis.RotationY, -2f, 2f);
            settings.setLimitedAxis(EAxis.RotationZ, -2f, 2f);
            for (EAxis axis : new EAxis[]{EAxis.TranslationX, EAxis.TranslationY, EAxis.TranslationZ}) {
                MotorSettings motor = settings.getMotorSettings(axis);
                motor.getSpringSettings().setFrequency(5f).setDamping(1f);
                motor.setForceLimit(150f);
            }
            for (EAxis axis : new EAxis[]{EAxis.RotationX, EAxis.RotationY, EAxis.RotationZ}) {
                settings.setMaxFriction(axis, SHOULDER_FRICTION * scale);
            }
            ArmIk.configureMotors(settings, scale);
        }, joltConstraint -> {
            // The target position is zero, where the joint was created
            joltConstraint.setMotorState(EAxis.TranslationX, EMotorState.Position);
            joltConstraint.setMotorState(EAxis.TranslationY, EMotorState.Position);
            joltConstraint.setMotorState(EAxis.TranslationZ, EMotorState.Position);
            motorJoint.activate(joltConstraint);
        });
        motorJoint.setConstraint(constraint);
        return motorJoint;
    }

    /**
     * @param friction the friction torque at scale 1, see {@link #SHOULDER_FRICTION}
     */
    private void createSwingTwistJoint(
            Body parent, Body child, RVec3Arg origin, float scale,
            Vec3Arg pivot, Vec3Arg parentTwistAxis, Vec3Arg childTwistAxis, Vec3Arg planeAxis,
            float normalHalfCone, float planeHalfCone, float maxTwist, float friction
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
            // The masses don't change with the scale, so gravity makes a torque proportional to the length of the limbs
            settings.setMaxFrictionTorque(friction * scale);
        });
    }

    /**
     * A real elbow only bends and lets the forearm roll, so a forearm going to the side turns the upper arm with it.
     * The forearm points forward when this joint is created, which is the middle of the range.
     */
    private ArmIk.MotorJoint createElbowJoint(Body shoulder, Body forearm, RVec3Arg origin, float scale, Vec3Arg pivot, Vec3Arg forearmAxis, Vec3Arg bendAxis) {
        ArmIk.MotorJoint motorJoint = new ArmIk.MotorJoint(
                Conversions.toJoml(forearmAxis), Conversions.toJoml(bendAxis), Conversions.toJoml(forearmAxis), Conversions.toJoml(bendAxis)
        );
        createSixDofJoint(shoulder, forearm, origin, scale, pivot, forearmAxis, bendAxis, -1.4f, 1.4f, ELBOW_MIN_BEND, ELBOW_MAX_BEND, -0.09f, 0.09f, ELBOW_FRICTION, motorJoint);
        return motorJoint;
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
        createSixDofJoint(forearm, wrist, origin, scale, pivot, handAxis, sideAxis, -0.2f, 0.2f, -0.6f, 0.35f, minBend, maxBend, WRIST_FRICTION, null);
    }

    /**
     * A joint with asymmetric limits: the twist is around X and the swing around Y and Z, where Z is X cross Y.
     *
     * @param friction the friction torque around every axis at scale 1, see {@link #SHOULDER_FRICTION}
     */
    private void createSixDofJoint(
            Body parent, Body child, RVec3Arg origin, float scale,
            Vec3Arg pivot, Vec3Arg axisX, Vec3Arg axisY,
            float minTwist, float maxTwist, float minSwingY, float maxSwingY, float minSwingZ, float maxSwingZ, float friction,
            @Nullable ArmIk.MotorJoint motorJoint
    ) {
        RVec3 position = Op.plus(origin, Op.star(scale, pivot));

        Constraint<SixDofConstraint> constraint = world.getConstraintManager().createConstraint(parent, child, ConstraintType.SIX_DOF, settings -> {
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
            settings.setMaxFriction(EAxis.RotationX, friction * scale);
            settings.setMaxFriction(EAxis.RotationY, friction * scale);
            settings.setMaxFriction(EAxis.RotationZ, friction * scale);
            if (motorJoint != null) {
                ArmIk.configureMotors(settings, scale);
            }
        }, joltConstraint -> {
            if (motorJoint != null) {
                motorJoint.activate(joltConstraint);
            }
        });
        if (motorJoint != null) {
            motorJoint.setConstraint(constraint);
        }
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
    public DefaultPlayerAvatarBody getBodyPart(PlayerAvatarPart bodyPart) {
        return bodyParts.get(bodyPart);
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
        bodyParts.forEach((bodyPart, body) -> {
                    VRBodyPartData bodyPartData = vrPose.getBodyPartData(bodyPart);
                    if (bodyPartData == null && (bodyPart == PlayerAvatarPart.LEFT_SHIN || bodyPart == PlayerAvatarPart.RIGHT_SHIN)) {
                        VRBodyPartData headData = vrPose.getBodyPartData(PlayerAvatarPart.HEAD); // todo: should be waist if present
                        Quat targetRotation = PlayerMath.getForwardHeadRotation(headData.getRotation());

                        Vec3 foot = Op.star(playerScale, pixels(bodyPart == PlayerAvatarPart.RIGHT_SHIN ? 2f : -2f, 0f, 0f));

                        bodyPartData = new VRBodyPartDataImpl(
                                Op.plus(vrPose.getOrigin(), Op.star(targetRotation, foot)),
                                targetRotation,
                                headData.getDirection()
                        );
                    }
                    body.setTrackingTarget(bodyPartData);
                }
        );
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
        wristDrives.forEach(WristDrive::remove);
        wristDrives.clear();
    }
}