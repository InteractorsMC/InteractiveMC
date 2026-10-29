/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.network;

import net.timtaran.interactivemc.body.player.packet.*;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.network.NetworkManager;

/**
 * The central registry that lists all network packets used by InteractiveMC.
 * <p>
 * Packets are sent and received through the {@link NetworkManager} of Interactivity.
 * </p>
 *
 * @author timtaran
 */
public class PacketRegistry {
    /**
     * Registers all packet types.
     * <p>
     * <b>Note:</b> This method must be called during the common initialization phase
     * of the mod (e.g., inside <code>onInitialize</code> or the common setup event).
     * </p>
     */
    public static void registerPackets() {
        NetworkManager networkManager = InteractivityAPI.getInstance().getNetworkManager();

        // --- Client to Server Packets (C2S) ---
        // These packets are sent by the client and handled on the server.

        networkManager.registerC2S(C2SFrameVRPosePacket.IDENTIFIER, C2SFrameVRPosePacket::decode);
        networkManager.registerC2S(C2SGrabPacket.IDENTIFIER, C2SGrabPacket::decode);
        networkManager.registerC2S(C2SReleasePacket.IDENTIFIER, C2SReleasePacket::decode);
        networkManager.registerC2S(C2STriggerStatePacket.IDENTIFIER, C2STriggerStatePacket::decode);

        // --- Server to Client Packets (S2C) ---
        // These packets are sent by the server and handled on the client.

        networkManager.registerS2C(S2CGrabResultPacket.IDENTIFIER, S2CGrabResultPacket::decode);
    }
}
