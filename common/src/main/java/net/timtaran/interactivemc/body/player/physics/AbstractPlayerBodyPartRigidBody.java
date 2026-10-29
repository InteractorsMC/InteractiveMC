/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.physics;

import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import net.minecraft.network.FriendlyByteBuf;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

import java.util.UUID;

/**
 * Base class for the rigid bodies of player body parts, holds the data synchronized with clients.
 *
 * @author timtaran
 */
public abstract class AbstractPlayerBodyPartRigidBody extends Body {
    /**
     * The half-extents (dimensions) of this body part.
     */
    private volatile Vec3 halfExtents = new Vec3(0.25f, 0.25f, 0.25f);
    /**
     * The type of body part (head, hands, etc.).
     */
    private volatile PlayerBodyPart bodyPart = PlayerBodyPart.HEAD;
    /**
     * The UUID of the player who owns this body part.
     */
    private volatile UUID playerId = UUID.randomUUID();

    protected AbstractPlayerBodyPartRigidBody(BodyType<? extends Body> type, PhysicsWorld world, UUID id) {
        super(type, world, id);
    }

    /**
     * Sets the body part data.
     * <p>
     * Has to be called before the body is spawned, as the data is not re-synchronized with clients.
     *
     * @param halfExtents the half-extents of the body part
     * @param bodyPart    the type of body part
     * @param playerId    the UUID of the player who owns this body part
     */
    public void setBodyPartData(Vec3Arg halfExtents, PlayerBodyPart bodyPart, UUID playerId) {
        this.halfExtents = new Vec3(halfExtents);
        this.bodyPart = bodyPart;
        this.playerId = playerId;
    }

    public Vec3Arg getHalfExtents() {
        return halfExtents;
    }

    public PlayerBodyPart getBodyPart() {
        return bodyPart;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public static void writeData(Body body, FriendlyByteBuf buf) {
        AbstractPlayerBodyPartRigidBody bodyPart = (AbstractPlayerBodyPartRigidBody) body;
        Vec3 halfExtents = bodyPart.halfExtents;

        buf.writeFloat(halfExtents.getX());
        buf.writeFloat(halfExtents.getY());
        buf.writeFloat(halfExtents.getZ());
        buf.writeEnum(bodyPart.bodyPart);
        buf.writeUUID(bodyPart.playerId);
    }

    public static void readData(Body body, FriendlyByteBuf buf) {
        AbstractPlayerBodyPartRigidBody bodyPart = (AbstractPlayerBodyPartRigidBody) body;

        bodyPart.halfExtents = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
        bodyPart.bodyPart = buf.readEnum(PlayerBodyPart.class);
        bodyPart.playerId = buf.readUUID();
    }
}
