/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.body;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatar;
import org.clwn.interactivemc.api.body.PlayerAvatarManager;
import org.clwn.interactivemc.api.body.PlayerAvatarProvider;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.interaction.PlayerInteractionManager;

import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.UUID;

public final class PlayerAvatarManagerImpl implements PlayerAvatarManager {
    public static final PlayerAvatarManagerImpl INSTANCE = new PlayerAvatarManagerImpl();

    private final Object2ObjectOpenHashMap<UUID, PlayerAvatar<?>> associatedBodies = new Object2ObjectOpenHashMap<>();

    private final List<PlayerAvatarProvider> bodyProviders;

    private PlayerAvatarManagerImpl() {
        this.bodyProviders = ServiceLoader.load(PlayerAvatarProvider.class).stream()
                .map(ServiceLoader.Provider::get)
                .sorted(Comparator.comparingInt(PlayerAvatarProvider::getPriority).reversed())
                .toList();
    }

    @Override
    public PlayerAvatar<?> createBody(Player player, float playerScale) {
        PlayerAvatar<?> playerAvatar = getAvailableBodyProviders(player).getFirst().createBody(player, playerScale);
        PlayerAvatar<?> previousBody = associatedBodies.put(player.getUUID(), playerAvatar);

        if (previousBody != null) {
            InteractiveMC.LOGGER.warn("Create body called without removing previous body. Make sure that code calling this is properly cleaning up bodies. Removing previous body.");
            this.cleanupBody(player, playerAvatar);
        }

        PlayerInteractionManager.INSTANCE.onPlayerCreate(player, playerAvatar);

        return playerAvatar;
    }

    @Override
    public PlayerAvatar<?> getPlayerBody(Player player) {
        return associatedBodies.get(player.getUUID());
    }

    public void applyTrackingData(Player player, VRPose vrPose) {
        PlayerAvatar<?> playerAvatar = associatedBodies.get(player.getUUID());
        if (playerAvatar != null) {
            playerAvatar.applyTrackingData(vrPose);
        }
    }

    @Override
    public void removeBody(Player player) {
        PlayerAvatar<?> playerAvatar = associatedBodies.remove(player.getUUID());
        this.cleanupBody(player, playerAvatar);
    }

    private void cleanupBody(Player player, PlayerAvatar<?> playerAvatar) {
        PlayerInteractionManager.INSTANCE.onPlayerRemove(player);
        playerAvatar.remove();
    }

    private List<PlayerAvatarProvider> getAvailableBodyProviders(Player player) {
        return this.bodyProviders.stream()
                .filter(playerAvatarProvider -> playerAvatarProvider.canBeUsedForPlayer(player))
                .toList();
    }

}
