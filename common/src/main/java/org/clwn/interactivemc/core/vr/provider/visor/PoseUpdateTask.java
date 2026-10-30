/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import net.minecraft.client.player.LocalPlayer;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.core.network.packet.c2s.FrameVRPosePacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.player.VRLocalPlayer;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.tasks.TaskType;
import org.vmstudio.visor.api.client.tasks.VisorTask;
import org.vmstudio.visor.api.common.addon.VisorAddon;

public class PoseUpdateTask extends VisorTask {
    public PoseUpdateTask(VisorAddon owner) {
        super(owner);
    }

    @Override
    protected void onRun(@Nullable LocalPlayer player) {
        VRLocalPlayer localPlayer = VisorAPI.client().getVRLocalPlayer();
        VRPose vrPose = VisorConversions.toInteractivemcType(localPlayer.getPoseData(PlayerPoseType.ROOM), localPlayer.isLeftHanded(), localPlayer.getFullHeightScale());
        InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(new FrameVRPosePacket(vrPose));
    }

    @Override
    protected void onClear(@Nullable LocalPlayer player) {

    }

    @Override
    public boolean isActive(@Nullable LocalPlayer player) {
        return VisorAPI.clientState().sceneType().isWorld();
    }

    @Override
    public @NotNull String getId() {
        return "interactivemc_pose_update";
    }

    @Override
    public @NotNull TaskType getType() {
        return TaskType.VR_PRE_RENDER;
    }
}
