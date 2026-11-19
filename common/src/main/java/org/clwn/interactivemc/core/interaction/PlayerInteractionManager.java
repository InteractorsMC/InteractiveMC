/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction;


import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.core.interaction.grab.GrabHandler;
import org.clwn.interactivemc.core.interaction.grab.PullHandler;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.event.PhysicsTickEvent;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;

import java.util.Map;

public class PlayerInteractionManager {
    private static final Map<Player, PlayerInteractionState> playerStates = new Object2ObjectArrayMap<>();

    public static void onPlayerCreate(Player player, PlayerBody playerBody) {
        playerStates.put(player, new PlayerInteractionState(playerBody));
    }

    public static void attemptGrab(ServerPhysicsWorld physicsWorld, Player player, PlayerBodyPart bodyPart) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return;
        }

        PlayerInteractionState.BodyPartData bodyPartData = playerState.getBodyPartData().get(bodyPart);
        if (bodyPartData.getGrabbedBody() != null) {
            return;
        }

        GrabHandler.GrabResult grabResult = GrabHandler.attemptGrab(physicsWorld, player, playerState, bodyPart);

        if (grabResult == null) {
            return;
        }

        bodyPartData.setGrabbedBody(grabResult.grabbedBody());
        bodyPartData.setConstraint(grabResult.grabConstraint());
    }

    public static void attemptRelease(ServerPhysicsWorld physicsWorld, Player player, PlayerBodyPart bodyPart) {
        PlayerInteractionState playerState = playerStates.get(player);
        if (playerState == null) {
            return;
        }

        PlayerInteractionState.BodyPartData bodyPartData = playerState.getBodyPartData().get(bodyPart);
        if (bodyPartData.getGrabbedBody() == null) {
            return;
        }

        if (bodyPartData.getConstraint() == null) {
            return;
        }

        GrabHandler.attemptRelease(physicsWorld, playerState, bodyPart);
        bodyPartData.setConstraint(null);
        bodyPartData.setGrabbedBody(null);
        bodyPartData.setGrabPoint(null);
        bodyPartData.setRetracting(false);
    }

    public static void onPlayerRemove(Player player) {
        PlayerInteractionState playerState = playerStates.remove(player);

    }

    @SubscribeEvent
    public static void onPhysicsTick(PhysicsTickEvent.PreTick event) {
        PullHandler.pullPlayerPreTick();
    }
}
