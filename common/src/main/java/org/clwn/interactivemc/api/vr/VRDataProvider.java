/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.vr;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.api.interaction.TriggerState;

import java.util.List;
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

    /**
     * @return what {@link #applyRecommendedSettings()} changes
     */
    List<Component> getRecommendedSettings();

    /**
     * Applies the VR mod settings InteractiveMC works best with and saves them.
     */
    void applyRecommendedSettings();

    HeldItemPose getHeldItemPose();
}
