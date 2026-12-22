/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction.grab;

import com.github.stephengold.joltjni.BodyInterface;
import com.github.stephengold.joltjni.BodyLockWrite;
import com.github.stephengold.joltjni.RVec3;
import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.ConstBodyLockInterfaceNoLock;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarBody;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.event.RemotePullStartEvent;
import org.clwn.interactivemc.core.interaction.PlayerInteractionState;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.world.SimulatedPhysicsWorld;
import org.clwn.interactivity.api.util.math.Conversions;

public final class PullHandler {
    private static final float PULL_THRESHOLD = 0.5f;
    private static final float REMOTE_GRAB_MAX_DISTANCE = 10f;
    private static final float PULL_MAGNITUDE_STIFFNESS = 45f;
    private static final float PULL_MAGNITUDE_DAMPING = 12f;
    private static final float PULL_MIN_FORCE = 5f;
    private static final float PULL_MAX_FORCE = 3500f;

    private PullHandler() {
    }

    /**
     * @return {@code false} if should be force released
     */
    public static boolean pullPlayerGrab(SimulatedPhysicsWorld physicsWorld, PlayerInteractionState playerState, PlayerAvatarPart avatarPart) {
        PlayerInteractionState.AvatarPartData partData = playerState.getBodyPartData().get(avatarPart);
        Body grabbedBody = partData.getGrabbedBody();
        var playerBody = playerState.getPlayerAvatar().getBodyPart(avatarPart);

        BodyInterface bodyInterface = physicsWorld.getJoltBridge().getBodyInterfaceNoLock();
        ConstBodyLockInterfaceNoLock lockInterface = physicsWorld.getJoltBridge().getBodyLockInterfaceNoLock();

        bodyInterface.activateBody(grabbedBody.getPhysicsId());

        try (BodyLockWrite lock = new BodyLockWrite(lockInterface, grabbedBody.getPhysicsId())) {
            com.github.stephengold.joltjni.Body body = lock.getBody();

            if (body.getMotionType() != EMotionType.Dynamic) {
                return false;
            }

            RVec3 bodyPos = body.getCenterOfMassPosition();
            RVec3 toTarget = Op.minus(PlayerAvatarBody.getWorldGrabPoint(playerBody), bodyPos);

            double distance = toTarget.length();

            if (distance > REMOTE_GRAB_MAX_DISTANCE) {
                return false;
            }

            Vec3 direction = toTarget.toVec3().normalized();

            Vec3 velocity = Conversions.toJolt(grabbedBody.getLinearVelocity());

            float velocityAlongDirection = velocity.dot(direction);

            float forceMagnitude =
                    (float) distance * PULL_MAGNITUDE_STIFFNESS
                            - velocityAlongDirection * PULL_MAGNITUDE_DAMPING;
            float inverseMass = body.getMotionProperties().getInverseMass();

            if (inverseMass <= 0.0f) {
                return false;
            }

            forceMagnitude /= inverseMass;
            forceMagnitude = Math.clamp(forceMagnitude, PULL_MIN_FORCE, PULL_MAX_FORCE);

            Vec3 force = Op.star(forceMagnitude, direction);

            body.addForce(force);
        }

        return true;
    }

    public static boolean shouldPull(SimulatedPhysicsWorld physicsWorld, Player player, PlayerInteractionState playerState, PlayerAvatarPart avatarPart) {
        PlayerInteractionState.AvatarPartData partData = playerState.getBodyPartData().get(avatarPart);
        var playerBody = playerState.getPlayerAvatar().getBodyPart(avatarPart);
        RVec3 direction = Op.minus(PlayerAvatarBody.getWorldGrabPoint(playerBody), Conversions.toJolt(partData.getGrabbedBody().getPosition())).normalized();

        double pullSpeed = direction.dot(Conversions.toJolt(playerBody.getLinearVelocity()).toRVec3());

        if (pullSpeed < PULL_THRESHOLD) {
            return false;
        }

        RemotePullStartEvent event = new RemotePullStartEvent(physicsWorld, partData.getGrabbedBody(), player, avatarPart);
        InteractivityAPI.getInstance().getEventBus().publishEvent(event);

        return !event.isCanceled();
    }
}
