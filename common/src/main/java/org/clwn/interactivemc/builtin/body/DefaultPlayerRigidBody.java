/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.ConstCollisionGroup;
import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.event.PhysicsTickEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.util.network.InteractivityCodecs;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class DefaultPlayerRigidBody extends Body {
    private boolean modifyingAllowed = true;

    @Getter
    private volatile UUID associatedPlayerId;

    @Getter
    private volatile PlayerBodyPart bodyPart;

    @Getter
    private volatile Vec3 size;

    private volatile int collisionSubGroup;

    private volatile Vec3 trackingOffset;

    @Getter
    private volatile Vec3 grabPoint;

    private volatile VRBodyPartData trackingTarget;

    public DefaultPlayerRigidBody(BodyType<? extends Body> type, PhysicsWorld physicsWorld, UUID uuid) {
        super(type, physicsWorld, uuid);
    }

    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        if (!(body instanceof DefaultPlayerRigidBody playerRigidBody)) {
            return Jolt.cInvalidBodyId;
        }

        playerRigidBody.modifyingAllowed = false;

        try (
                ShapeSettings shapeSettings = new BoxShapeSettings(
                        new Vec3(playerRigidBody.size.getX() / 2, playerRigidBody.size.getY() / 2, playerRigidBody.size.getZ() / 2)
                );
                GroupFilterTable filter = new GroupFilterTable(0);
                ConstCollisionGroup collisionGroup = new CollisionGroup(filter, 1, playerRigidBody.collisionSubGroup);
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Dynamic);
            bcs.setObjectLayer(ObjectLayer.MOVING.getValue());
            bcs.setCollisionGroup(collisionGroup);
            return factory.create(shapeSettings, bcs);
        }
    }

    public void init(Player associatedPlayer, PlayerBodyPart bodyPart, Vec3 size, int collisionSubGroup, Vec3 trackingOffset, Vec3 grabPoint) {
        if (!modifyingAllowed) {
            return;
        }

        this.associatedPlayerId = associatedPlayer.getUUID();
        this.bodyPart = bodyPart;
        this.size = size;
        this.collisionSubGroup = collisionSubGroup;
        this.trackingOffset = trackingOffset;
        this.grabPoint = grabPoint;
        // setSize will be called before body instantination and sync, so data sync is not needed here
    }

    /**
     * @param trackingTarget the pose this body moves to every physics tick, {@code null} to leave it to the joints
     */
    public void setTrackingTarget(@Nullable VRBodyPartData trackingTarget) {
        this.trackingTarget = trackingTarget;
    }

    @SubscribeEvent
    public void onPrePhysicsTick(PhysicsTickEvent.PrePhysicsTickEvent event) {
        VRBodyPartData target = this.trackingTarget;
        if (target == null || !(event.getPhysicsWorld() instanceof ServerPhysicsWorld world)) {
            return;
        }

        // Works on dynamic bodies too: sets velocities that reach the target in deltaTime
        world.getJoltBridge().getBodyInterface().moveKinematic(
                world.getBodyManager().getJoltBodyId(this),
                Op.plus(target.getPosition(), Op.star(target.getRotation(), trackingOffset)),
                target.getRotation(),
                event.getDeltaTime()
        );
    }

    public static void writeData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerRigidBody playerRigidBody)) {
            return;
        }

        buf.writeUUID(playerRigidBody.associatedPlayerId);
        buf.writeEnum(playerRigidBody.bodyPart);
        InteractivityCodecs.writeVec3(buf, playerRigidBody.trackingOffset);
    }

    public static void readData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerRigidBody playerRigidBody)) {
            return;
        }

        playerRigidBody.associatedPlayerId = buf.readUUID();
        playerRigidBody.bodyPart = buf.readEnum(PlayerBodyPart.class);
        playerRigidBody.size = InteractivityCodecs.readVec3(buf);
    }
}
