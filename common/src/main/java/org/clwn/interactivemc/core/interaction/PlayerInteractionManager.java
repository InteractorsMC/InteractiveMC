/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction;


import com.github.stephengold.joltjni.SixDofConstraint;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatar;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.event.GrabReleaseEvent;
import org.clwn.interactivemc.api.interaction.GrabManager;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivemc.core.interaction.grab.GrabHandler;
import org.clwn.interactivemc.core.interaction.grab.PullHandler;
import org.clwn.interactivemc.core.interaction.trigger.TriggerStateHandler;
import org.clwn.interactivemc.core.network.packet.s2c.GrabResultPacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.physics.event.PhysicsTickEvent;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.physics.world.SimulatedPhysicsWorld;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class PlayerInteractionManager implements GrabManager {
    public static final PlayerInteractionManager INSTANCE = new PlayerInteractionManager();

    private final Map<Player, PlayerInteractionState> playerStates = new Object2ObjectArrayMap<>();

    private PlayerInteractionManager() {
    }

    public void init() {
        InteractivityAPI.getInstance().getEventBus().registerListener(PlayerInteractionManager.class, false);
    }

    public void onPlayerCreate(Player player, PlayerAvatar<?> playerAvatar) {
        playerStates.put(player, new PlayerInteractionState(playerAvatar));
    }

    public void attemptGrab(ServerPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return;
        }

        PlayerInteractionState.AvatarPartData avatarPartData = playerState.getBodyPartData().get(bodyPart);
        if (avatarPartData.getGrabbedBody() != null) {
            return;
        }

        GrabHandler.GrabResult grabResult = GrabHandler.attemptGrab(physicsWorld, player, playerState, bodyPart);

        if (grabResult == null) {
            return;
        }

        avatarPartData.setGrabbedBody(grabResult.grabbedBody());
        avatarPartData.setConstraint(grabResult.grabConstraint());
        avatarPartData.setAttached(grabResult.isAttached());

        if (player instanceof ServerPlayer serverPlayer) {
            InteractivityAPI.getInstance().getNetworkManager().sendPacketToPlayer(
                    serverPlayer,
                    new GrabResultPacket(
                            bodyPart,
                            grabResult.grabbedBody().getUuid(),
                            grabResult.grabConstraint() != null
                    )
            );
        }
    }

    public void attemptRelease(ServerPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return;
        }

        PlayerInteractionState.AvatarPartData avatarPartData = playerState.getBodyPartData().get(bodyPart);
        if (avatarPartData.getGrabbedBody() == null) {
            return;
        }

        boolean wasAttached = avatarPartData.getConstraint() != null;

        if (wasAttached) {
            GrabReleaseEvent grabReleaseEvent = new GrabReleaseEvent(physicsWorld, avatarPartData.getGrabbedBody(), player, bodyPart);
            InteractivityAPI.getInstance().getEventBus().publishEvent(grabReleaseEvent);

            if (grabReleaseEvent.isCanceled()) {
                return;
            }

            GrabHandler.attemptRelease(physicsWorld, playerState, bodyPart);
        }

        avatarPartData.resetGrab();

        if (player instanceof ServerPlayer serverPlayer) {
            InteractivityAPI.getInstance().getNetworkManager().sendPacketToPlayer(
                    serverPlayer,
                    new GrabResultPacket(
                            bodyPart,
                            null,
                            wasAttached
                    )
            );
        }
    }

    public void onPlayerRemove(Player player) {
        PlayerInteractionState playerState = playerStates.remove(player);

    }

    @Override
    public @Nullable Body getGrabbedBody(Player player, PlayerAvatarPart bodyPart) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return null;
        }

        return playerState.getBodyPartData().get(bodyPart).getGrabbedBody();
    }

    @Override
    public @Nullable Constraint<SixDofConstraint> getGrabConstraint(Player player, PlayerAvatarPart bodyPart) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return null;
        }

        return playerState.getBodyPartData().get(bodyPart).getConstraint();
    }


    public void updateGripState(ServerPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart, GripState gripState) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return;
        }

        if (gripState == GripState.PRESS) {
            attemptGrab(physicsWorld, player, bodyPart);
        } else {
            attemptRelease(physicsWorld, player, bodyPart);
        }
    }

    public void updateTriggerState(ServerPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart, TriggerState triggerState) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return;
        }

        PlayerInteractionState.AvatarPartData avatarPartData = playerState.getBodyPartData().get(bodyPart);
        avatarPartData.setTriggerState(triggerState);

        if (avatarPartData.getGrabbedBody() == null || avatarPartData.getConstraint() == null) {
            return;
        }

        TriggerStateHandler.onTriggerState(physicsWorld, player, bodyPart, avatarPartData.getGrabbedBody(), triggerState);
    }

    @SubscribeEvent
    public static void onPrePhysicsTick(PhysicsTickEvent.PreTick event) {
        if (!(event.getPhysicsWorld() instanceof ServerPhysicsWorld physicsWorld)) {
            return;
        }

        INSTANCE.playerStates.forEach((player, playerState) -> playerState.getBodyPartData().forEach((avatarPart, avatarPartData) -> {
            if (playerState.getPlayerAvatar().getBodyPart(avatarPart).getPhysicsWorld() != physicsWorld) {
                return;
            }

            if (avatarPartData.isRetracting()) {
                if (!PullHandler.pullPlayerGrab(physicsWorld, playerState, avatarPart)) {
                    INSTANCE.attemptRelease(physicsWorld, player, avatarPart);
                }
            }
        }));
    }

    @SubscribeEvent
    public static void onPhysicsTick(PhysicsTickEvent.PostTick event) {
        if (!(event.getPhysicsWorld() instanceof SimulatedPhysicsWorld physicsWorld)) {
            return;
        }

        INSTANCE.playerStates.forEach((player, playerState) -> playerState.getBodyPartData().forEach((bodyPart, avatarPartData) -> {
            if (avatarPartData.getGrabbedBody() == null || avatarPartData.isAttached() || playerState.getPlayerAvatar().getBodyPart(bodyPart).getPhysicsWorld() != physicsWorld) {
                return;
            }

            if (avatarPartData.isRetracting()) {
                if (GrabHandler.attachIfWithinReach(physicsWorld, player, playerState, bodyPart)) {
                    avatarPartData.setRetracting(false);
                    avatarPartData.setAttached(true);
                }
            } else {
                if (PullHandler.shouldPull(physicsWorld, player, playerState, bodyPart)) {
                    avatarPartData.setRetracting(true);
                }
            }
        }));
    }
}
