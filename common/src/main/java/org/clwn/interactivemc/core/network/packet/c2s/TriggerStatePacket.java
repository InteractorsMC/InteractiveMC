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
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.interaction.PlayerInteractionManager;
import org.clwn.interactivemc.core.network.packet.BodyPartInteractionPacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.network.PacketContext;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;

/**
 * Client-to-Server packet for updating the player's trigger state.
 *
 * @author timtaran
 */
public class TriggerStatePacket extends BodyPartInteractionPacket {
    public static final ResourceLocation IDENTIFIER = InteractiveMC.id("trigger_state");

    /**
     * The new trigger state to set.
     */
    @Getter
    private final TriggerState triggerState;

    /**
     * Constructs a new grab request packet.
     *
     * @param playerAvatarPart the body part performing the trigger action
     * @param triggerState   the trigger state to set
     */
    public TriggerStatePacket(PlayerAvatarPart playerAvatarPart, TriggerState triggerState) {
        super(playerAvatarPart);
        this.triggerState = triggerState;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        super.encode(buf);
        buf.writeEnum(triggerState);
    }

    /**
     * Decodes a grab packet from a network buffer.
     *
     * @param buf the buffer to read from
     * @return a new instance of the grab packet
     */
    public static TriggerStatePacket decode(FriendlyByteBuf buf) {
        return new TriggerStatePacket(buf.readEnum(PlayerAvatarPart.class), buf.readEnum(TriggerState.class));
    }

    @Override
    public ResourceLocation getIdentifier() {
        return IDENTIFIER;
    }

    /**
     * Handles the trigger state update packet on the server side.
     * <p>
     * This method executes on the physics world thread and notifies grabbed body (if any) of the new trigger state.
     * </p>
     *
     * @param context the packet context containing the player and network info
     */
    @Override
    public void handle(@Nullable PacketContext context) {
        if (context == null) return;

        PhysicsWorld physicsWorld = InteractivityAPI.getInstance().getPhysicsPipeline().getPhysicsWorld(context.player().level());

        if (physicsWorld instanceof ServerPhysicsWorld serverPhysicsWorld) {
            serverPhysicsWorld.execute(() ->
                    PlayerInteractionManager.INSTANCE.updateTriggerState(serverPhysicsWorld, context.player(), getPlayerAvatarPart(), triggerState)
            );
        }
    }
}
