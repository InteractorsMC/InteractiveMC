/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.neoforge.event;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.clwn.interactivemc.event.player.PlayerLifecycleEvents;
import org.clwn.interactivemc.event.tick.ServerTickEvents;

/**
 * Forwards NeoForge events to the common event handlers.
 *
 * @author timtaran
 */
public class EventNotifierNeoforge {
    @SubscribeEvent
    public static void playerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        PlayerLifecycleEvents.spawnPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void playerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        PlayerLifecycleEvents.spawnPlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void playerQuit(PlayerEvent.PlayerLoggedOutEvent event) {
        PlayerLifecycleEvents.removePlayer(event.getEntity());
    }

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            ServerTickEvents.onLevelTickPost(serverLevel);
        }
    }
}
