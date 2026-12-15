/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarProvider;


public class DefaultAvatarProvider implements PlayerAvatarProvider {
    @Override
    public DefaultPlayerAvatar createBody(Player player, float playerScale) {
        return new DefaultPlayerAvatar(player, playerScale);
    }

    @Override
    public boolean canBeUsedForPlayer(Player player) {
        return true;
    }
}
