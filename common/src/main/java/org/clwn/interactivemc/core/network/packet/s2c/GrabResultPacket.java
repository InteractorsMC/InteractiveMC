/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.network.packet.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.core.network.packet.BodyPartInteractionPacket;
import org.clwn.interactivemc.core.network.packet.c2s.GripStatePacket;
import org.clwn.interactivemc.core.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.network.PacketContext;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Server-to-Client packet containing the result of a grab action.
 * <p>
 * This packet is sent from the server in response to a {@link GripStatePacket},
 * containing the UUID of the successfully grabbed body or null if the grab failed.
 *
 * @author timtaran
 */
public class GrabResultPacket extends BodyPartInteractionPacket {
    public static final ResourceLocation IDENTIFIER = InteractiveMCIdentifier.get("grab_result");

    private static final UUID NULL_UUID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    /**
     * Whether the grab was successful or not.
     */
    private final boolean isBodyPresent;

    /**
     * The UUID of the grabbed body.
     */
    private final UUID grabbedBodyUUID;

    /**
     * Whether the grabbed body is attached to the player or not.
     */
    private final boolean isAttached;

    /**
     * Constructs a new grab result packet.
     *
     * @param playerBodyPart the body part that performed the grab
     * @param grabbedBodyUUID the UUID of the grabbed body, or null if grab failed
     */
    public GrabResultPacket(PlayerBodyPart playerBodyPart, @Nullable UUID grabbedBodyUUID, boolean isAttached) {
        super(playerBodyPart);

        if (grabbedBodyUUID == null) {
            isBodyPresent = false;
            this.grabbedBodyUUID = NULL_UUID;
        }
        else {
            isBodyPresent = true;
            this.grabbedBodyUUID = grabbedBodyUUID;
        }

        this.isAttached = isAttached;
    }

    /**
     * Decodes a grab result packet from a network buffer.
     *
     * @param buf the buffer to read from
     * @return a new instance of the grab result packet
     */
    public static GrabResultPacket decode(FriendlyByteBuf buf) {
        PlayerBodyPart playerBodyPart = buf.readEnum(PlayerBodyPart.class);

        boolean isBodyPresent = buf.readBoolean();

        if (isBodyPresent) {
            return new GrabResultPacket(playerBodyPart, buf.readUUID(), buf.readBoolean());
        }
        else {
            return new GrabResultPacket(playerBodyPart, null, buf.readBoolean());
        }
    }

    @Override
    public ResourceLocation getIdentifier() {
        return IDENTIFIER;
    }

    /**
     * Encodes the packet data into a network buffer.
     *
     * @param buf the buffer to write to
     */
    @Override
    public void encode(FriendlyByteBuf buf) {
        super.encode(buf);

        buf.writeBoolean(isBodyPresent);

        if (isBodyPresent) {
            buf.writeUUID(grabbedBodyUUID);
        }

        buf.writeBoolean(isAttached);
    }


    @Nullable
    public UUID getGrabbedBodyUUID() {
        if (isBodyPresent)
            return grabbedBodyUUID;
        else
            return null;
    }

    /**
     * Handles the grab result on the client side.
     * <p>
     * Updates the client-side data store with the UUID of the grabbed body.
     * </p>
     *
     * @param context the packet context containing the player and network info
     */
    @Override
    public void handle(@Nullable PacketContext context) {
        if (context == null) return;
        // todo
//        PlayerBodyPart playerBodyPart = getPlayerBodyPart();
//        UUID currentId = getGrabbedBodyUUID();
//
//        UUID previousId = ClientPlayerBodyDataStore.grabbedBodies.put(playerBodyPart, currentId);
//
//        System.out.println(ClientPlayerBodyDataStore.grabbedBodies);
//
//        if (Objects.equals(previousId, currentId)) {
//            return;
//        }
//
//        if (previousId != null) {
//            Body oldBody = InteractivityClientUtils.getBody(previousId);
//            if (oldBody instanceof IGrabbable grabbable) {
//                grabbable.onReleaseClient(context.player(), playerBodyPart, isAttached);
//            }
//        }
//
//        if (currentId != null) {
//            Body newBody = InteractivityClientUtils.getBody(currentId);
//            if (newBody instanceof IGrabbable grabbable) {
//                grabbable.onGrabClient(context.player(), playerBodyPart, isAttached);
//            }
//        }
    }
}
