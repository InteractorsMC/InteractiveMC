/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.BodyInterface;
import com.github.stephengold.joltjni.MotorSettings;
import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.SixDofConstraint;
import com.github.stephengold.joltjni.enumerate.EAxis;
import com.github.stephengold.joltjni.enumerate.EConstraintSpace;
import com.github.stephengold.joltjni.enumerate.EMotorState;
import com.github.stephengold.joltjni.enumerate.ESpringMode;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import org.clwn.interactivemc.builtin.registry.BodyRegistry;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.RemovalReason;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.physics.constraint.ConstraintType;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;

final class WristDrive {
    private static final float FORCE_LIMIT = 600f;
    private static final float TORQUE_LIMIT = 80f;

    private static final float STIFFNESS = 40_000f;
    private static final float DAMPING = 1_500f;
    private static final float ANGULAR_STIFFNESS = 3_000f;
    private static final float ANGULAR_DAMPING = 120f;

    private static final float SNAP_DISTANCE = 2f;

    private static final EAxis[] TRANSLATION_AXES = {EAxis.TranslationX, EAxis.TranslationY, EAxis.TranslationZ};
    private static final EAxis[] ROTATION_AXES = {EAxis.RotationX, EAxis.RotationY, EAxis.RotationZ};

    private final ServerPhysicsWorld world;
    private final Body hand;
    private final float scale;
    private final WristTargetBody target;
    private final Constraint<SixDofConstraint> constraint;

    private volatile @Nullable SixDofConstraint joltConstraint;
    private boolean enabled;

    WristDrive(ServerPhysicsWorld world, Body hand, RVec3Arg position, float scale) {
        this.world = world;
        this.hand = hand;
        this.scale = scale;
        this.target = world.getBodyManager().spawnBody(BodyRegistry.DEFAULT_WRIST_TARGET, position, new Quat(), body -> {});

        this.constraint = world.getConstraintManager().createConstraint(target, hand, ConstraintType.SIX_DOF, settings -> {
            settings.setSpace(EConstraintSpace.LocalToBodyCom);
            for (EAxis axis : TRANSLATION_AXES) {
                settings.makeFreeAxis(axis);
                MotorSettings motor = settings.getMotorSettings(axis);
                motor.getSpringSettings().setMode(ESpringMode.StiffnessAndDamping).setStiffness(STIFFNESS).setDamping(DAMPING);
                motor.setForceLimit(FORCE_LIMIT);
            }
            for (EAxis axis : ROTATION_AXES) {
                settings.makeFreeAxis(axis);
                MotorSettings motor = settings.getMotorSettings(axis);
                motor.getSpringSettings().setMode(ESpringMode.StiffnessAndDamping).setStiffness(ANGULAR_STIFFNESS).setDamping(ANGULAR_DAMPING);
                motor.setTorqueLimit(TORQUE_LIMIT * scale);
            }
        }, joltConstraint -> this.joltConstraint = joltConstraint);
    }

    void moveTo(RVec3Arg position, QuatArg rotation, float deltaTime) {
        BodyInterface bodyInterface = world.getJoltBridge().getBodyInterface();
        int handId = world.getBodyManager().getJoltBodyId(hand);

        setEnabled(true);
        bodyInterface.moveKinematic(world.getBodyManager().getJoltBodyId(target), position, rotation, deltaTime);

        if (Op.minus(bodyInterface.getPosition(handId), position).length() > SNAP_DISTANCE * scale) {
            bodyInterface.moveKinematic(handId, position, rotation, deltaTime);
        }
    }

    void release() {
        setEnabled(false);
    }

    private void setEnabled(boolean enabled) {
        SixDofConstraint joltConstraint = this.joltConstraint;
        if (this.enabled == enabled || joltConstraint == null || constraint.getState() != Constraint.State.ACTIVE) {
            return;
        }

        this.enabled = enabled;
        EMotorState state = enabled ? EMotorState.Position : EMotorState.Off;
        for (EAxis axis : TRANSLATION_AXES) {
            joltConstraint.setMotorState(axis, state);
        }
        for (EAxis axis : ROTATION_AXES) {
            joltConstraint.setMotorState(axis, state);
        }
    }

    void remove() {
        world.getBodyManager().removeBody(target, RemovalReason.DISCARD);
    }
}
