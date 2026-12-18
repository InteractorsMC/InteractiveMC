/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.vr;

import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.api.interaction.TriggerState;

import java.util.function.Consumer;

public interface VRDataProvider {
    @FunctionalInterface
    interface TriggerStateUpdateListener {
        /**
         * @return if consumed
         */
        boolean onTriggerStateUpdate(PlayerAvatarPart playerAvatarPart, TriggerState triggerState);
    }

    @FunctionalInterface
    interface GripStateUpdateListener {
        /**
         * @return if consumed
         */
        boolean onGripStateUpdate(PlayerAvatarPart playerAvatarPart, GripState gripState);
    }

    // shared
    void init();

    /**
     * @return render pose for local player, any world-relative pose for others
     */
    VRPose getPlayerPose(Player player);

    // client-only
    void initClient(TriggerStateUpdateListener triggerStateUpdateListener, GripStateUpdateListener gripStateUpdateListener);

    void startPoseUpdate(Consumer<VRPose> vrPoseUpdateListener);

    void stopPoseUpdate();

    // server-only
    // todo: might be replaced with history as it were done before (then could be also used as bridge between vr mods)
    //  upd. actually we can simply check velocity of player body and don't do anything weird
    boolean shouldPullBeTriggered(Player player);
}
