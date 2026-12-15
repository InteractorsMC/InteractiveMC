/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.network.packet.c2s;

import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.interaction.PlayerInteractionManager;
import org.clwn.interactivemc.core.network.packet.BodyPartInteractionPacket;
import org.clwn.interactivemc.core.network.packet.s2c.GrabResultPacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.network.PacketContext;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;

/**
 * Client-to-Server packet requesting a grab action.
 * <p>
 * This packet is sent from the client when a player attempts to grab an object
 * using their specified hand. The server processes this request and sends back
 * a {@link GrabResultPacket} with the result.
 *
 * @author timtaran
 */
public class GripStatePacket extends BodyPartInteractionPacket {
    public static final ResourceLocation IDENTIFIER = InteractiveMC.id("grab");

    @Getter
    private final GripState gripState;

    /**
     * Constructs a new grab request packet.
     *
     * @param playerAvatarPart the body part attempting to grab
     */
    public GripStatePacket(PlayerAvatarPart playerAvatarPart, GripState gripState) {
        super(playerAvatarPart);
        this.gripState = gripState;
    }

    /**
     * Decodes a grab packet from a network buffer.
     *
     * @param buf the buffer to read from
     * @return a new instance of the grab packet
     */
    public static GripStatePacket decode(FriendlyByteBuf buf) {
        return new GripStatePacket(buf.readEnum(PlayerAvatarPart.class), buf.readEnum(GripState.class));
    }

    @Override
    public ResourceLocation getIdentifier() {
        return IDENTIFIER;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        super.encode(buf);
        buf.writeEnum(this.gripState);
    }

    /**
     * Handles the grab request on the server side.
     * <p>
     * This method executes on the physics world thread to ensure thread safety,
     * then sends the result back to the client.
     * </p>
     *
     * @param context the packet context containing the player and network info
     */
    @Override
    public void handle(@Nullable PacketContext context) {
        if (context == null) return;

        PhysicsWorld physicsWorld = InteractivityAPI.getInstance().getPhysicsPipeline().getPhysicsWorld(context.player().level());

        if (physicsWorld instanceof ServerPhysicsWorld serverPhysicsWorld) {
            serverPhysicsWorld.execute(() -> {
                        if (gripState == GripState.PRESS) {
                            PlayerInteractionManager.attemptGrab(serverPhysicsWorld, context.player(), getPlayerAvatarPart());
                        } else {
                            PlayerInteractionManager.attemptRelease(serverPhysicsWorld, context.player(), getPlayerAvatarPart());
                        }
                    }
            );
        }
    }
}
