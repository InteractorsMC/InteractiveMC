/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.vr.VRDataProvider;
import org.clwn.interactivemc.api.vr.VRPose;
import org.vmstudio.visor.api.VisorAPI;

import java.util.function.Consumer;

public class VisorDataProvider implements VRDataProvider {
    public static VisorDataProvider INSTANCE = new VisorDataProvider();

    TriggerStateUpdateListener triggerStateUpdateListener;
    GripStateUpdateListener gripStateUpdateListener;
    Consumer<VRPose> vrPoseUpdateListener;

    @Override
    public VRPose getPlayerPose(Player player) {
        return null;
    }

    @Override
    public void init() {
        VisorAPI.registerAddon(new InteractiveMCVisorAddon());
    }

    @Override
    public void initClient(TriggerStateUpdateListener triggerStateUpdateListener, GripStateUpdateListener gripStateUpdateListener) {

    }

    @Override
    public void startPoseUpdate(Consumer<VRPose> vrPoseUpdateListener) {

    }

    @Override
    public void stopPoseUpdate() {

    }

    @Override
    public boolean shouldPullBeTriggered(Player player) {
        return false;
    }
}
