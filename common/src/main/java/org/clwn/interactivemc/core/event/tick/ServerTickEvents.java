/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package org.clwn.interactivemc.core.event.tick;

import net.minecraft.server.level.ServerLevel;

public class ServerTickEvents {
    private ServerTickEvents() {
    }

    /**
     * Called by the platform at the end of every server level tick.
     *
     * @param level the server level
     */
    public static void onLevelTickPost(ServerLevel level) {
        bodyPullHandler(level);
        playerScaleHandler(level);
    }

    /**
     * Checks if pull gesture triggered.
     *
     * @param level the server level
     */
    private static void bodyPullHandler(ServerLevel level) {
        // todo:
//        ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(level);
//        if (physicsWorld == null) return;
//
//        physicsWorld.execute(() -> {
//            for (ServerPlayer player : level.players()) {
//                for (PlayerBodyPart bodyPart : PlayerBodyPart.values()) {
//                    PlayerBodyManager.get(physicsWorld).updatePullState(player, bodyPart);
//                }
//            }
//        });
    }

    /**
     * Checks if player scale changed and body respawn required.
     *
     * @param level the server level
     */
    private static void playerScaleHandler(ServerLevel level) {
        // todo:
//        for (ServerPlayer player : level.players()) {
//            VRPose vrPlayerData = ProviderRegistry.getVrPlayerDataProvider().getVrPose(player);
//
//            if (vrPlayerData == null) return;
//
//            if (PlayerBodyDataStore.playerData.get(player.getUUID()).isScaleUpdateRequired(vrPlayerData.getPlayerScale())) {
//                ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(player.level());
//                if (physicsWorld == null) continue;
//
//                physicsWorld.execute(() ->
//                        PlayerBodyManager.get(physicsWorld).spawnPlayer(player));
//            }
//        }
    }
}
