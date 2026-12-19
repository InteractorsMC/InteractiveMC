/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.MotorSettings;
import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.SixDofConstraint;
import com.github.stephengold.joltjni.SixDofConstraintSettings;
import com.github.stephengold.joltjni.enumerate.EAxis;
import com.github.stephengold.joltjni.enumerate.EMotorState;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.util.math.Conversions;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;

/**
 * Two-bone IK for the arms. Every physics tick the elbow is placed from the shoulder and the tracked hand, bending only
 * around the elbow's hinge, and rotation motors drive the shoulder and the elbow there. Friction alone lets gravity pull
 * the elbow down, and leaves the upper arm where the last push put it instead of following the hand.
 */
final class ArmIk {
    /**
     * Spring of the rotation motors.
     */
    private static final float MOTOR_FREQUENCY = 8f;
    private static final float MOTOR_DAMPING = 1f;

    /**
     * The torque limit of the motors in N m at scale 1, so collisions still win against them.
     */
    private static final float TORQUE_LIMIT = 40f;

    /**
     * Where the elbow points when the side axis of the hand runs along the arm, in waist space: out to the side, down
     * (always 1) and back.
     */
    private static final float POLE_OUT = 0.6f;
    private static final float POLE_BACK = 0.4f;

    /**
     * How much the elbow bends around the side axis of the hand, against the pole above (1). The whole arm turns with
     * the hand, so the elbow stays a plain hinge and the arm keeps its blocky look.
     */
    private static final float HINGE_FROM_HAND = 3f;

    private static final EAxis[] ROTATION_AXES = {EAxis.RotationX, EAxis.RotationY, EAxis.RotationZ};

    private final Body waist;
    private final List<Arm> arms;

    ArmIk(Body waist, List<Arm> arms) {
        this.waist = waist;
        this.arms = arms;
    }

    /**
     * Sets the rotation motors of a joint the IK drives. Its friction does nothing on the axes they run on.
     */
    static void configureMotors(SixDofConstraintSettings settings, float scale) {
        for (EAxis axis : ROTATION_AXES) {
            MotorSettings motor = settings.getMotorSettings(axis);
            motor.getSpringSettings().setFrequency(MOTOR_FREQUENCY).setDamping(MOTOR_DAMPING);
            motor.setTorqueLimits(-TORQUE_LIMIT * scale, TORQUE_LIMIT * scale);
        }
    }

    /**
     * Must run on the physics thread, once per tick, after the tracking targets were set.
     */
    void solve() {
        Quaternionf waistRotation = Conversions.toJoml(waist.getRotation());
        for (Arm arm : arms) {
            arm.solve(waistRotation);
        }
    }

    /**
     * A joint driven by the IK, with its constraint frames in body space (the bodies have identity rotation at rest).
     */
    static final class MotorJoint {
        private final Quaternionf frame1;
        private final Quaternionf frame2;

        private volatile @Nullable Constraint<SixDofConstraint> constraint;
        private volatile @Nullable SixDofConstraint joltConstraint;

        MotorJoint(Vector3fc axisX1, Vector3fc axisY1, Vector3fc axisX2, Vector3fc axisY2) {
            this.frame1 = frameOf(axisX1, axisY1);
            this.frame2 = frameOf(axisX2, axisY2);
        }

        void setConstraint(Constraint<SixDofConstraint> constraint) {
            this.constraint = constraint;
        }

        /**
         * Called on the physics thread once the Jolt constraint exists.
         */
        void activate(SixDofConstraint joltConstraint) {
            for (EAxis axis : ROTATION_AXES) {
                joltConstraint.setMotorState(axis, EMotorState.Position);
            }
            this.joltConstraint = joltConstraint;
        }

        private @Nullable SixDofConstraint get() {
            Constraint<SixDofConstraint> constraint = this.constraint;
            return constraint != null && constraint.getState() == Constraint.State.ACTIVE ? joltConstraint : null;
        }

        /**
         * Drives the joint to have its child at {@code childRotation} when its parent is at {@code parentRotation}.
         */
        private void setTarget(SixDofConstraint joltConstraint, Quaternionf parentRotation, Quaternionf childRotation) {
            Quaternionf target = new Quaternionf(parentRotation).mul(frame1).conjugate()
                    .mul(new Quaternionf(childRotation).mul(frame2))
                    .normalize();
            joltConstraint.setTargetOrientationCs(new Quat(target.x, target.y, target.z, target.w));
        }
    }

    /**
     * One arm, with what it needs from the rest pose. All vectors are in meters, in body space.
     */
    static final class Arm {
        /**
         * 1 for the right arm, -1 for the left one.
         */
        private final int side;
        private final DefaultPlayerAvatarBody upperArm;
        private final DefaultPlayerAvatarBody hand;
        private final MotorJoint shoulder;
        private final MotorJoint elbow;

        /**
         * Where the shoulder pivot is on the upper arm, and the wrist pivot on the hand.
         */
        private final Vector3f shoulderOnUpperArm;
        private final Vector3f wristOnHand;

        /**
         * From the shoulder pivot to the elbow pivot, and from the elbow pivot to the wrist pivot.
         */
        private final Vector3f upper;
        private final Vector3f forearm;

        /**
         * The elbow's bend axis, the Y axis of its constraint frame, in upper arm space.
         */
        private final Vector3f hinge;
        private final float minBend;
        private final float maxBend;

        Arm(
                int side, DefaultPlayerAvatarBody upperArm, DefaultPlayerAvatarBody hand, MotorJoint shoulder, MotorJoint elbow,
                Vector3fc shoulderPivot, Vector3fc elbowPivot, Vector3fc wristPivot, Vector3fc upperArmCenter, Vector3fc handCenter,
                float minBend, float maxBend
        ) {
            this.side = side;
            this.upperArm = upperArm;
            this.hand = hand;
            this.shoulder = shoulder;
            this.elbow = elbow;
            this.shoulderOnUpperArm = new Vector3f(shoulderPivot).sub(upperArmCenter);
            this.wristOnHand = new Vector3f(wristPivot).sub(handCenter);
            this.upper = new Vector3f(elbowPivot).sub(shoulderPivot);
            this.forearm = new Vector3f(wristPivot).sub(elbowPivot);
            this.hinge = elbow.frame1.transform(new Vector3f(0f, 1f, 0f));
            this.minBend = minBend;
            this.maxBend = maxBend;
        }

        /**
         * The hinge angle is solved so the shoulder-wrist distance matches, then the upper arm is turned so that line
         * points at the wrist (where the tracked hand will be) with the hinge along the side axis of the hand.
         */
        private void solve(Quaternionf waistRotation) {
            SixDofConstraint shoulderConstraint = shoulder.get();
            SixDofConstraint elbowConstraint = elbow.get();
            VRBodyPartData handTarget = hand.getTrackingTarget();
            if (shoulderConstraint == null || elbowConstraint == null || handTarget == null) {
                return;
            }

            // Where the shoulder is on the upper arm: the joint lets it slide a few pixels (a shrug), which moves the whole arm
            Vector3d shoulderPosition = Conversions.toJoml(upperArm.getPosition())
                    .add(Conversions.toJoml(upperArm.getRotation()).transform(new Vector3f(shoulderOnUpperArm)));
            Quaternionf handRotation = Conversions.toJoml(handTarget.getRotation());
            Vector3d wristPosition = Conversions.toJoml(hand.getTargetBodyPosition(handTarget))
                    .add(handRotation.transform(new Vector3f(wristOnHand)));
            Vector3f toWrist = new Vector3f(
                    (float) (wristPosition.x - shoulderPosition.x),
                    (float) (wristPosition.y - shoulderPosition.y),
                    (float) (wristPosition.z - shoulderPosition.z)
            );
            float distance = toWrist.length();
            if (distance < 1e-5f) {
                return;
            }

            float bend = solveBend(distance);

            // The shoulder-wrist line in the rest pose at that bend, and which way the elbow sticks out of it
            Vector3f restLine = rotateAroundHinge(forearm, bend).add(upper);
            Vector3f restDirection = new Vector3f(restLine).normalize();
            Vector3f restOut = new Vector3f(restDirection).mul(-upper.dot(restDirection)).add(upper).normalize();

            // Where the elbow bends around: the side axis of the hand, so the whole arm turns with it. Where that axis
            // runs along the arm, the elbow points down, out and back from the waist instead
            Vector3f direction = toWrist.div(distance);
            Vector3f pole = waistRotation.transform(new Vector3f(side * POLE_OUT, -1f, POLE_BACK));
            pole.sub(new Vector3f(direction).mul(pole.dot(direction)));
            if (pole.lengthSquared() > 1e-8f) {
                pole.normalize();
            }
            float poleSide = new Vector3f(restDirection).cross(restOut).dot(hinge) < 0f ? -1f : 1f;
            Vector3f bendAxis = new Vector3f(direction).cross(pole).mul(poleSide)
                    .add(handRotation.transform(new Vector3f(hinge)).mul(HINGE_FROM_HAND));
            bendAxis.sub(new Vector3f(direction).mul(bendAxis.dot(direction)));
            if (bendAxis.lengthSquared() < 1e-8f) {
                return;
            }

            // The bodies have identity rotation at rest, so this is the rotation of the upper arm
            Quaternionf upperRotation = frameOf(direction, bendAxis).mul(frameOf(restDirection, hinge).conjugate());
            Quaternionf forearmRotation = new Quaternionf(upperRotation).rotateAxis(bend, hinge);

            shoulder.setTarget(shoulderConstraint, waistRotation, upperRotation);
            elbow.setTarget(elbowConstraint, upperRotation, forearmRotation);
        }

        /**
         * Solves {@code |upper + R(hinge, bend) * forearm| = distance}, written as {@code a cos(bend) + b sin(bend) = k}.
         * Of the two solutions it takes the one inside the elbow's range, out of reach the nearest end of it.
         */
        private float solveBend(float distance) {
            Vector3f forearmAlong = new Vector3f(hinge).mul(hinge.dot(forearm));
            Vector3f forearmAcross = new Vector3f(forearm).sub(forearmAlong);
            float a = upper.dot(forearmAcross);
            float b = upper.dot(new Vector3f(hinge).cross(forearmAcross));
            float k = (distance * distance - upper.lengthSquared() - forearm.lengthSquared()) / 2f - upper.dot(forearmAlong);
            float r = (float) Math.hypot(a, b);
            float phi = (float) Math.atan2(b, a);
            float spread = (float) Math.acos(Math.clamp(r > 1e-9f ? k / r : 1f, -1f, 1f));

            float first = clampBend(phi + spread);
            float second = clampBend(phi - spread);
            return miss(first, distance) <= miss(second, distance) ? first : second;
        }

        private float clampBend(float angle) {
            float wrapped = (float) Math.atan2(Math.sin(angle), Math.cos(angle));
            return Math.clamp(wrapped, minBend, maxBend);
        }

        private float miss(float bend, float distance) {
            return Math.abs(rotateAroundHinge(forearm, bend).add(upper).length() - distance);
        }

        private Vector3f rotateAroundHinge(Vector3fc vector, float angle) {
            return new Vector3f(vector).rotateAxis(angle, hinge.x, hinge.y, hinge.z);
        }
    }

    /**
     * @return the rotation that turns X to {@code axisX} and Y to {@code axisY} (made perpendicular to it)
     */
    private static Quaternionf frameOf(Vector3fc axisX, Vector3fc axisY) {
        Vector3f x = new Vector3f(axisX).normalize();
        Vector3f z = new Vector3f(x).cross(axisY).normalize();
        Vector3f y = new Vector3f(z).cross(x);
        return new Quaternionf().setFromNormalized(new Matrix3f(x, y, z));
    }
}