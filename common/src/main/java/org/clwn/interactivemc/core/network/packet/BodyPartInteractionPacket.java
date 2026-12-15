/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.network.packet;

import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivity.api.network.NetworkPacket;

/**
 * Base class for packets that involve player body parts interactions.
 * <p>
 * This abstract class provides common functionality for packets that need to
 * specify which body part is performing the action.
 *
 * @author timtaran
 */
public abstract class BodyPartInteractionPacket implements NetworkPacket {
    /**
     * The body part that is performing this interaction.
     */
    @Getter
    private final PlayerAvatarPart playerAvatarPart;

    /**
     * Constructs a new hand interaction packet.
     *
     * @param playerAvatarPart the body part performing the interaction
     */
    protected BodyPartInteractionPacket(PlayerAvatarPart playerAvatarPart) {
        this.playerAvatarPart = playerAvatarPart;
    }

    /**
     * Encodes the packet data into a network buffer.
     *
     * @param buf the buffer to write to
     */
    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(playerAvatarPart);
    }
}
