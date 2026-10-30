/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.api.body;

import net.minecraft.world.entity.player.Player;

public interface PlayerBodyProvider {
    // todo: fbt + height calibration

    /**
     * Initializes physical bodies for player.
     * <p>
     * The recommended full body implementation is:
     * <ul>
     *     <li>Create Ragdoll with all defined {@link PlayerBodyPart} body parts</li>
     *     <li>todo: provide more documentation after built-in implementation</li>
     * </ul>
     * @param player
     * @param playerScale
     */
    PlayerBody createBody(Player player, float playerScale);

    PlayerBody getPlayerBody(Player player);

    void removeBody(Player player);

    boolean canBeUsedForPlayer(Player player);

    default int getPriority() {
        return 1000;
    }
}
