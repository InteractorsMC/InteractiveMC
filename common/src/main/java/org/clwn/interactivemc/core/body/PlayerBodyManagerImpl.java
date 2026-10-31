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
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyManager;
import org.clwn.interactivemc.api.body.PlayerBodyProvider;
import org.clwn.interactivemc.core.InteractiveMC;

import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.UUID;

public final class PlayerBodyManagerImpl implements PlayerBodyManager {
    public static final PlayerBodyManagerImpl INSTANCE = new PlayerBodyManagerImpl();

    private final Object2ObjectOpenHashMap<UUID, PlayerBody> associatedBodies = new Object2ObjectOpenHashMap<>();

    private final List<PlayerBodyProvider> bodyProviders;

    private PlayerBodyManagerImpl() {
        this.bodyProviders = ServiceLoader.load(PlayerBodyProvider.class).stream()
                .map(ServiceLoader.Provider::get)
                .sorted(Comparator.comparingInt(PlayerBodyProvider::getPriority).reversed())
                .toList();
    }

    @Override
    public PlayerBody createBody(Player player, float playerScale) {
        System.out.println(playerScale);
        PlayerBody playerBody = getAvailableBodyProviders(player).getFirst().createBody(player, playerScale);
        PlayerBody previousBody = associatedBodies.put(player.getUUID(), playerBody);

        if (previousBody != null) {
            InteractiveMC.LOGGER.warn("Create body called without removing previous body. Make sure that code calling this is properly cleaning up bodies. Removing previous body.");
            previousBody.remove();
        }

        return playerBody;
    }

    @Override
    public PlayerBody getPlayerBody(Player player) {
        return associatedBodies.get(player.getUUID());
    }

    @Override
    public void removeBody(Player player) {
        PlayerBody playerBody = associatedBodies.remove(player.getUUID());
        playerBody.remove();
    }

    private List<PlayerBodyProvider> getAvailableBodyProviders(Player player) {
        return this.bodyProviders.stream()
                .filter(playerBodyProvider -> playerBodyProvider.canBeUsedForPlayer(player))
                .toList();
    }

}
