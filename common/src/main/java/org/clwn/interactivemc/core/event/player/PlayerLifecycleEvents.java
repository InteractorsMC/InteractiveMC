/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.event.player;

import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.core.body.PlayerAvatarManagerImpl;
import org.clwn.interactivity.core.physics.PhysicsPipelineImpl;

/**
 * Handles player lifecycle events such as joining, respawning, and leaving the game.
 */
public class PlayerLifecycleEvents {
    // todo: similar to interactivity logic
    private PlayerLifecycleEvents() {
    }

    // todo handle dimension traveling

    /**
     * Spawns player bodies when a player joins or respawns.
     * <p>
     * this method should be called by vr providers
     * @param player the player that joined or respawned
     */
    public static void spawnPlayer(Player player) {
        // todo: respawn player
        PhysicsPipelineImpl.INSTANCE.getPhysicsWorld(player.level()).execute(() -> PlayerAvatarManagerImpl.INSTANCE.createBody(
                player,
                VRProvider.CURRENT_VR_PROVIDER.getDataProvider().getPlayerPose(player).getPlayerScale()
        ));
    }

    /**
     * Removes player bodies when a player leaves the game.
     *
     * @param player the player that left
     */
    public static void removePlayer(Player player) {
        PhysicsPipelineImpl.INSTANCE.getPhysicsWorld(player.level()).execute(() -> PlayerAvatarManagerImpl.INSTANCE.removeBody(player));
    }
}
