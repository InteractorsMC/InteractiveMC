/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.neoforge.event;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.timtaran.interactivemc.event.player.PlayerLifecycleEvents;
import net.timtaran.interactivemc.event.tick.ServerTickEvents;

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
