/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.fabric.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.timtaran.interactivemc.event.player.PlayerLifecycleEvents;

/**
 * Forwards Fabric events to the common event handlers.
 *
 * @author timtaran
 */
public class EventNotifierFabric {
    public static void registerEvents() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> PlayerLifecycleEvents.spawnPlayer(handler.getPlayer()));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> PlayerLifecycleEvents.spawnPlayer(newPlayer));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PlayerLifecycleEvents.removePlayer(handler.getPlayer()));

        ServerTickEvents.END_WORLD_TICK.register(net.timtaran.interactivemc.event.tick.ServerTickEvents::onLevelTickPost);
    }
}
