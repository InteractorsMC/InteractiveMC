/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.timtaran.interactivemc.body.player.PlayerBodyManager;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import net.timtaran.interactivemc.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.network.PacketContext;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;

/**
 * Client-to-Server packet requesting a grab action.
 * <p>
 * This packet is sent from the client when a player attempts to grab an object
 * using their specified hand. The server processes this request and sends back
 * a {@link S2CGrabResultPacket} with the result.
 *
 * @author timtaran
 */
public class C2SGrabPacket extends HandInteractionPacket {
    public static final ResourceLocation IDENTIFIER = InteractiveMCIdentifier.get("grab");

    /**
     * Constructs a new grab request packet.
     *
     * @param playerBodyPart the body part attempting to grab
     */
    public C2SGrabPacket(PlayerBodyPart playerBodyPart) {
        super(playerBodyPart);
    }

    /**
     * Decodes a grab packet from a network buffer.
     *
     * @param buf the buffer to read from
     * @return a new instance of the grab packet
     */
    public static C2SGrabPacket decode(FriendlyByteBuf buf) {
        return new C2SGrabPacket(buf.readEnum(PlayerBodyPart.class));
    }

    @Override
    public ResourceLocation getIdentifier() {
        return IDENTIFIER;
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

        ServerPhysicsWorld physicsWorld = PlayerBodyManager.getPhysicsWorld(context.player().level());
        if (physicsWorld != null)
            physicsWorld.execute(() ->
                    PlayerBodyManager.get(physicsWorld).grab(context.player(), getPlayerBodyPart(), true)
            );
    }
}
