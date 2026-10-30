/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.network.packet.c2s;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.clwn.interactivemc.api.InteractiveMCApi;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRBodyPartDataImpl;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.api.vr.VRPoseImpl;
import org.clwn.interactivemc.core.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.network.NetworkPacket;
import org.clwn.interactivity.api.network.PacketContext;
import org.clwn.interactivity.api.util.network.InteractivityCodecs;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Client-to-Server packet for updating the player's VR pose.
 * <p>
 * This packet is sent every frame from the client to transmit the current position
 * and rotation data for all VR body parts. The server stores this data for physics
 * simulation and network replication to other players.
 *
 * @author timtaran
 */
public class FrameVRPosePacket implements NetworkPacket {
    public static final ResourceLocation IDENTIFIER = InteractiveMCIdentifier.get("frame_vr_pose");

    private final VRPose pose;

    public FrameVRPosePacket(VRPose pose) {
        this.pose = pose;
    }

    @Override
    public ResourceLocation getIdentifier() {
        return IDENTIFIER;
    }

    private static VRBodyPartData readBodyPartData(FriendlyByteBuf buf) {
        boolean present = buf.readBoolean();
        if (!present) return null;

        return new VRBodyPartDataImpl(
                InteractivityCodecs.readVec3(buf),
                InteractivityCodecs.readQuat(buf),
                InteractivityCodecs.readVec3(buf)
        );
    }

    public static FrameVRPosePacket decode(FriendlyByteBuf buf) {
        // Read all body parts into a map (stored by enum key)
        Map<PlayerBodyPart, VRBodyPartData> map = new EnumMap<>(PlayerBodyPart.class);
        for (PlayerBodyPart part : PlayerBodyPart.values()) {
            map.put(part, readBodyPartData(buf));
        }

        return new FrameVRPosePacket(
                new VRPoseImpl(
                        map,
                        buf.readBoolean(),
                        buf.readFloat()
                )
        );
    }

    private static void writeBodyPartData(FriendlyByteBuf buf, @Nullable VRBodyPartData data) {
        buf.writeBoolean(data != null);
        if (data == null) return;

        InteractivityCodecs.writeVec3(buf, data.getPosition());
        InteractivityCodecs.writeQuat(buf, data.getRotation());
        InteractivityCodecs.writeVec3(buf, data.getDirection());
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        for (PlayerBodyPart part : PlayerBodyPart.values()) {
            writeBodyPartData(buf, pose.getBodyPartData(part));
        }

        buf.writeBoolean(pose.isLeftHanded());
        buf.writeFloat(pose.getPlayerScale());
    }

    @Override
    public void handle(@Nullable PacketContext context) {
        if (context == null) return;

        InteractivityAPI.getInstance().getPhysicsPipeline().getPhysicsWorld(context.player().level()).execute(() ->
        InteractiveMCApi.getInstance().getPlayerBodyManager().getProvider(context.player()).getPlayerBody(context.player())
                .applyTrackingData(this.pose)
        );
    }
}
