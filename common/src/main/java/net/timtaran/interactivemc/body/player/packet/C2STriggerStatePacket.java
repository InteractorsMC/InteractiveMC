/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.packet;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.timtaran.interactivemc.body.player.PlayerBodyManager;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import net.timtaran.interactivemc.body.player.interaction.TriggerState;
import net.timtaran.interactivemc.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.network.PacketContext;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;

/**
 * Client-to-Server packet for updating the player's trigger state.
 *
 * @author timtaran
 */
public class C2STriggerStatePacket extends HandInteractionPacket {
    public static final ResourceLocation IDENTIFIER = InteractiveMCIdentifier.get("trigger_state");

    /**
     * The new trigger state to set.
     */
    private final TriggerState triggerState;

    /**
     * Constructs a new grab request packet.
     *
     * @param playerBodyPart the body part performing the trigger action
     * @param triggerState   the trigger state to set
     */
    public C2STriggerStatePacket(PlayerBodyPart playerBodyPart, TriggerState triggerState) {
        super(playerBodyPart);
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
    public static C2STriggerStatePacket decode(FriendlyByteBuf buf) {
        return new C2STriggerStatePacket(buf.readEnum(PlayerBodyPart.class), buf.readEnum(TriggerState.class));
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

        ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(context.player().level());
        if (physicsWorld != null)
            physicsWorld.execute(() -> PlayerBodyManager.get(physicsWorld).updateTriggerState(context.player(), getPlayerBodyPart(), triggerState));

    }
}
