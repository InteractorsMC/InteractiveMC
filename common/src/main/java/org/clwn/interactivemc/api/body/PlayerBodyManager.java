/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.body;

import net.minecraft.world.entity.player.Player;

public interface PlayerBodyManager {
    /**
     * @see PlayerBodyProvider
     */
    PlayerBody createBody(Player player, float playerScale);

    PlayerBody getPlayerBody(Player player);

    void removeBody(Player player);

}
