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
import org.clwn.interactivemc.api.body.PlayerBodyManager;
import org.clwn.interactivemc.api.body.PlayerBodyProvider;

import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.UUID;

public final class PlayerBodyManagerImpl implements PlayerBodyManager {
    public static final PlayerBodyManagerImpl INSTANCE = new PlayerBodyManagerImpl();

    private final Object2ObjectOpenHashMap<UUID, PlayerBodyProvider> associatedBodyProviders = new Object2ObjectOpenHashMap<>();

    private final List<PlayerBodyProvider> bodyProviders;

    private PlayerBodyManagerImpl() {
        this.bodyProviders = ServiceLoader.load(PlayerBodyProvider.class).stream()
                .map(ServiceLoader.Provider::get)
                .sorted(Comparator.comparingInt(PlayerBodyProvider::getPriority))
                .toList();
    }

    @Override
    public PlayerBodyProvider getProvider(Player player) {
        return associatedBodyProviders.computeIfAbsent(
                player.getUUID(),
                (uuid) -> getAvailableBodyProviders(player).getFirst()
        );
    }

    public void resetProvider(Player player) {
        associatedBodyProviders.remove(player.getUUID());
    }

    private List<PlayerBodyProvider> getAvailableBodyProviders(Player player) {
        return this.bodyProviders.stream()
                .filter(playerBodyProvider -> playerBodyProvider.canBeUsedForPlayer(player))
                .toList();
    }

}
