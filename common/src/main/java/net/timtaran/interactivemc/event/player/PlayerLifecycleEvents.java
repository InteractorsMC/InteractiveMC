package net.timtaran.interactivemc.event.player;

import net.minecraft.world.entity.player.Player;
import net.timtaran.interactivemc.body.player.PlayerBodyManager;
import net.timtaran.interactivemc.body.player.data.PlayerData;
import net.timtaran.interactivemc.body.player.store.PlayerBodyDataStore;
import net.timtaran.interactivemc.init.registry.ProviderRegistry;
import net.timtaran.interactivemc.util.vr.data.VRPose;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;

/**
 * Handles player lifecycle events such as joining, respawning, and leaving the game.
 * <p>
 * This class is notified of player lifecycle events by the platform and manages the creation and removal
 * of player bodies in the physics world accordingly.
 *
 * @author timtaran
 */
public class PlayerLifecycleEvents {
    private PlayerLifecycleEvents() {
    }

    // todo handle dimension traveling

    /**
     * Spawns player bodies when a player joins or respawns.
     *
     * @param player the player that joined or respawned
     */
    public static void spawnPlayer(Player player) {
        VRPose vrPlayerData = ProviderRegistry.getVrPlayerDataProvider().getVrPose(player);
        PlayerBodyDataStore.playerData.put(
                player.getUUID(),
                vrPlayerData == null ?
                        new PlayerData(null, 1f) :
                        new PlayerData(vrPlayerData, vrPlayerData.getPlayerScale())
        );

        ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(player.level());
        if (physicsWorld == null) return;

        physicsWorld.execute(() ->
                PlayerBodyManager.get(physicsWorld).spawnPlayer(player));
    }

    /**
     * Removes player bodies when a player leaves the game.
     *
     * @param player the player that left
     */
    public static void removePlayer(Player player) {
        PlayerBodyDataStore.playerData.remove(player.getUUID());

        ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(player.level());
        if (physicsWorld == null) return;

        physicsWorld.execute(() ->
                PlayerBodyManager.get(physicsWorld).removePlayer(player));
    }
}
