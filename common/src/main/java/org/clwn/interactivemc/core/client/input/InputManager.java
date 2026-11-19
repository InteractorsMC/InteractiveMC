/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.client.input;

import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.core.network.packet.c2s.GripStatePacket;
import org.clwn.interactivemc.core.network.packet.c2s.TriggerStatePacket;
import org.clwn.interactivity.api.InteractivityAPI;

public class InputManager {
    public static void init() {
        VRProvider.CURRENT_VR_PROVIDER.getDataProvider().initClient(
                (playerBodyPart, triggerState) -> {
                        InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(
                                new TriggerStatePacket(playerBodyPart, triggerState)
                        );
                        return false; // todo
                        },
                (playerBodyPart, gripState) -> {
                    InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(
                            new GripStatePacket(playerBodyPart, gripState)
                    );
                    return true; // todo
                }
        );
    }
}
