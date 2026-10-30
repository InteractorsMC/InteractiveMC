/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.network;

import org.clwn.interactivemc.core.network.packet.c2s.FrameVRPosePacket;
import org.clwn.interactivemc.core.network.packet.c2s.TriggerStatePacket;
import org.clwn.interactivemc.core.network.packet.c2s.GripStatePacket;
import org.clwn.interactivemc.core.network.packet.s2c.GrabResultPacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.network.NetworkManager;

public class PacketRegistry {
    public static void registerPackets() {
        NetworkManager networkManager = InteractivityAPI.getInstance().getNetworkManager();

        // --- Client to Server Packets (C2S) ---
        // These packets are sent by the client and handled on the server.

        networkManager.registerC2S(FrameVRPosePacket.IDENTIFIER, FrameVRPosePacket::decode);
        networkManager.registerC2S(GripStatePacket.IDENTIFIER, GripStatePacket::decode);
        networkManager.registerC2S(TriggerStatePacket.IDENTIFIER, TriggerStatePacket::decode);

        // --- Server to Client Packets (S2C) ---
        // These packets are sent by the server and handled on the client.

        networkManager.registerS2C(GrabResultPacket.IDENTIFIER, GrabResultPacket::decode);
    }
}
