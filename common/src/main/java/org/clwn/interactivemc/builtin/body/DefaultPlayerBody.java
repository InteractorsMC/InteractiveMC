/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.world.SimulatedPhysicsWorld;

import java.util.EnumMap;

public class DefaultPlayerBody implements PlayerBody {
    private final EnumMap<PlayerBodyPart, Body> bodyByBodyPart = new EnumMap<>(PlayerBodyPart.class);
    private enum PlayerModelPart {
        HEAD(
                PlayerBodyPart.HEAD,
                new Vec3(0.5f, 0.5f, 0.5f),
                new Vec3(0f, 0f, 0f),
                new Vec3(0d, 0.035f, 0.1f),
                new Vec3(0f, 0f, 0f)
        );

        public final PlayerBodyPart playerBodyPart;
        public final Vec3Arg size;
        private final Vec3Arg localPivot;
        private final Vec3Arg trackingOffset;
        private final Vec3Arg grabPoint;

        PlayerModelPart(PlayerBodyPart playerBodyPart, Vec3 size, Vec3 localPivot, Vec3Arg trackingOffset, Vec3Arg grabPoint) {
            this.playerBodyPart = playerBodyPart;
            this.size = size;
            this.localPivot = localPivot;
            this.trackingOffset = trackingOffset;
            this.grabPoint = grabPoint;
        }
    }

    public DefaultPlayerBody(Player player, float playerScale) {
        System.out.println("hello");
        System.out.println(playerScale);

        for (PlayerModelPart modelPart : PlayerModelPart.values()) {
            Body body = createBodyPart(modelPart, player, playerScale);
            this.bodyByBodyPart.put(modelPart.playerBodyPart, body);
        }
    }

    private Body createBodyPart(PlayerModelPart modelPart, Player player, float playerScale) {
        System.out.println("player scale: " + playerScale);
        Vec3 halfExtents = Op.star(size)

        if (!(InteractivityAPI.getInstance().getPhysicsPipeline().getPhysicsWorld(player.level()) instanceof SimulatedPhysicsWorld physicsWorld)) {
            return null;
        }

        VxTransform transform = new VxTransform(
                VxConversions.toJolt(player.position().add(partType.getLocalPivot().multiply(playerScale, playerScale, playerScale)).add(new net.minecraft.world.phys.Vec3(0, 2, 0))),
                new Quat()
        );

        PlayerBodyPartRigidBody bodyPart = world.getBodyManager().createBody(
                BodyRegistry.PLAYER_BODY_PART,
                transform,
                EMotionType.Dynamic,
                EActivation.Activate,
                body -> {
                    body.setServerData(PlayerBodyPartRigidBody.DATA_HALF_EXTENTS, halfExtents);
                    body.setServerData(PlayerBodyPartRigidBody.DATA_PLAYER_ID, player.getUUID());
                    body.setServerData(PlayerBodyPartRigidBody.DATA_BODY_PART, partType);
                }
        );

        try (SixDofConstraintSettings settings = new SixDofConstraintSettings()) {
            settings.setSpace(EConstraintSpace.LocalToBodyCom);

            settings.setPosition1(new RVec3());
            settings.setPosition2(new RVec3());

            settings.setAxisX1(new Vec3(1f, 0f, 0f));
            settings.setAxisY1(new Vec3(0f, 1f, 0f));
            settings.setAxisX2(new Vec3(1f, 0f, 0f));
            settings.setAxisY2(new Vec3(0f, 1f, 0f));

            settings.setLimitedAxis(EAxis.TranslationX, -0.5f, 0.5f);
            settings.setLimitedAxis(EAxis.TranslationY, -0.5f, 0.5f);
            settings.setLimitedAxis(EAxis.TranslationZ, -0.5f, 0.5f);
            settings.setLimitedAxis(EAxis.RotationX, -0.5f, 0.5f);
            settings.setLimitedAxis(EAxis.RotationY, -0.5f, 0.5f);
            settings.setLimitedAxis(EAxis.RotationZ, -0.5f, 0.5f);

            MotorSettings linearMotor = new MotorSettings(6.0f, 1.0f, 90f / (VxJoltBridge.INSTANCE.getJoltBody(world, bodyPart.getBodyId()).getMotionProperties().getInverseMass()), 0f);
            settings.setMotorSettings(EAxis.TranslationX, linearMotor);
            settings.setMotorSettings(EAxis.TranslationY, linearMotor);
            settings.setMotorSettings(EAxis.TranslationZ, linearMotor);

            MotorSettings angularMotor = new MotorSettings(18.0f, 1.0f, 0f, 1600.0f);
            settings.setMotorSettings(EAxis.RotationX, angularMotor);
            settings.setMotorSettings(EAxis.RotationY, angularMotor);
            settings.setMotorSettings(EAxis.RotationZ, angularMotor);

            // Create the constraint. It will be activated automatically once both bodies are loaded.
            VxConstraint constraint = world.getConstraintManager().createConstraint(settings, bodyPartGhost.getPhysicsId(), bodyPart.getPhysicsId());
            constraint.setPersistent(false);
            bodyPartGhost.setLinkedConstraint(constraint);
        }

        return new PlayerBodyPartData(bodyPart.getPhysicsId(), bodyPartGhost.getPhysicsId(), TriggerState.RELEASE, null);
    }

    @Override
    public Body getBodyPart(PlayerBodyPart bodyPart) {
        return null;
    }

    @Override
    public RVec3Arg getBodyPartGrabPoint(PlayerBodyPart bodyPart) {
        return null;
    }

    @Override
    public void applyTrackingData(VRPose vrPose) {

    }

    @Override
    public void resize(float newScale) {

    }

    @Override
    public void remove() {

    }
}
