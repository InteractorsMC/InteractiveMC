/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyProvider;

import java.util.UUID;

public class DefaultBodyProvider implements PlayerBodyProvider {
    private final Object2ObjectOpenHashMap<UUID, DefaultPlayerBody> associatedBodies = new Object2ObjectOpenHashMap<>();

    @Override
    public PlayerBody createBody(Player player, float playerScale) {
        DefaultPlayerBody playerBody = new DefaultPlayerBody();
        associatedBodies.put(player.getUUID(), playerBody);
        return playerBody;
    }

    @Override
    public PlayerBody getPlayerBody(Player player) {
        return associatedBodies.get(player.getUUID());
    }

    @Override
    public void removeBody(Player player) {
        DefaultPlayerBody playerBody = associatedBodies.remove(player);
        if (playerBody == null) {
            return;
        }

        playerBody.close();
    }

    @Override
    public boolean canBeUsedForPlayer(Player player) {
        return true;
    }
}
