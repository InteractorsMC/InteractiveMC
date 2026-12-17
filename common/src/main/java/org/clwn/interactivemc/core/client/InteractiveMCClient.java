/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.client;

import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.core.client.input.InputManager;
import org.clwn.interactivemc.core.network.packet.c2s.FrameVRPosePacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.core.client.event.lifecycle.ClientLevelLifecycleEvents;

public class InteractiveMCClient {
    public static void init() {
        InputManager.init();

        ClientLevelLifecycleEvents.LEVEL_LOAD_EVENT.subscribe(event ->
                VRProvider.CURRENT_VR_PROVIDER.getDataProvider().startPoseUpdate(
                        vrPose -> InteractivityAPI.getInstance()
                                    .getNetworkManager()
                                .sendPacketToServer(new FrameVRPosePacket(new FilteredVRPose(vrPose))))
        );

        ClientLevelLifecycleEvents.LEVEL_UNLOAD_EVENT.subscribe(event ->
                VRProvider.CURRENT_VR_PROVIDER.getDataProvider().stopPoseUpdate()
        );
    }
}
