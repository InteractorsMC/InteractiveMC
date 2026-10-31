/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.fabric.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.clwn.interactivemc.core.event.player.PlayerLifecycleEvents;

/**
 * Forwards Fabric events to the common event handlers.
 *
 * @author timtaran
 */
public class EventNotifierFabric {
    public static void registerEvents() {
        // ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> PlayerLifecycleEvents.spawnPlayer(handler.getPlayer()));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> PlayerLifecycleEvents.spawnPlayer(newPlayer));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PlayerLifecycleEvents.removePlayer(handler.getPlayer()));

        ServerTickEvents.END_WORLD_TICK.register(org.clwn.interactivemc.core.event.tick.ServerTickEvents::onLevelTickPost);
    }
}
