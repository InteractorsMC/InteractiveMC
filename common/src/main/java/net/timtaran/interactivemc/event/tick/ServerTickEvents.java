/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.event.tick;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.timtaran.interactivemc.body.player.PlayerBodyManager;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import net.timtaran.interactivemc.body.player.store.PlayerBodyDataStore;
import net.timtaran.interactivemc.init.registry.ProviderRegistry;
import net.timtaran.interactivemc.util.vr.VRPoseHistoryImpl;
import net.timtaran.interactivemc.util.vr.data.VRPose;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;

public class ServerTickEvents {
    private ServerTickEvents() {
    }

    /**
     * Called by the platform at the end of every server level tick.
     *
     * @param level the server level
     */
    public static void onLevelTickPost(ServerLevel level) {
        vrPoseHistorian(level);
        bodyPullHandler(level);
        playerScaleHandler(level);
    }

    private static void vrPoseHistorian(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            VRPoseHistoryImpl poseHistory = (VRPoseHistoryImpl) ProviderRegistry.getVrPlayerDataProvider().getPoseHistory(player);

            VRPose vrPose = ProviderRegistry.getVrPlayerDataProvider().getVrPose(player);

            if (vrPose == null)
                continue;

            poseHistory.addPose(ProviderRegistry.getVrPlayerDataProvider().getVrPose(player), player.position());
        }
    }

    /**
     * Checks if pull gesture triggered.
     *
     * @param level the server level
     */
    private static void bodyPullHandler(ServerLevel level) {
        ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(level);
        if (physicsWorld == null) return;

        physicsWorld.execute(() -> {
            for (ServerPlayer player : level.players()) {
                for (PlayerBodyPart bodyPart : PlayerBodyPart.values()) {
                    PlayerBodyManager.get(physicsWorld).updatePullState(player, bodyPart);
                }
            }
        });
    }

    /**
     * Checks if player scale changed and body respawn required.
     *
     * @param level the server level
     */
    private static void playerScaleHandler(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            VRPose vrPlayerData = ProviderRegistry.getVrPlayerDataProvider().getVrPose(player);

            if (vrPlayerData == null) return;

            if (PlayerBodyDataStore.playerData.get(player.getUUID()).isScaleUpdateRequired(vrPlayerData.getPlayerScale())) {
                ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(player.level());
                if (physicsWorld == null) continue;

                physicsWorld.execute(() ->
                        PlayerBodyManager.get(physicsWorld).spawnPlayer(player));
            }
        }
    }
}
