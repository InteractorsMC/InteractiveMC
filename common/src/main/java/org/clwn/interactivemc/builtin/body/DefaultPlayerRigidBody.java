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
import com.github.stephengold.joltjni.enumerate.EOverrideMassProperties;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.ConstCollisionGroup;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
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
    /**
     * Jolt ignores collisions inside a group when the filters differ, so every body has to use this same instance.
     * It is in a holder because the natives are not loaded yet when this class is.
     */
    private static final class CollisionFilter {
        static final GroupFilterTable TABLE = createTable();

        private static GroupFilterTable createTable() {
            GroupFilterTable table = new GroupFilterTable(PlayerBodyPart.values().length);
            // Only the parts connected with a joint go through each other
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.RIGHT_SHOULDER, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.LEFT_SHOULDER, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.RIGHT_FOREARM, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.LEFT_FOREARM, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.RIGHT_WRIST, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.LEFT_WRIST, PlayerBodyPart.HEAD);
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.RIGHT_SHOULDER);
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.RIGHT_FOREARM);
            disable(table, PlayerBodyPart.RIGHT_SHOULDER, PlayerBodyPart.RIGHT_FOREARM);
            disable(table, PlayerBodyPart.RIGHT_FOREARM, PlayerBodyPart.RIGHT_WRIST);
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.RIGHT_HIP);
            disable(table, PlayerBodyPart.RIGHT_HIP, PlayerBodyPart.RIGHT_SHIN);
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.LEFT_SHOULDER);
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.LEFT_FOREARM);
            disable(table, PlayerBodyPart.LEFT_SHOULDER, PlayerBodyPart.LEFT_FOREARM);
            disable(table, PlayerBodyPart.LEFT_FOREARM, PlayerBodyPart.LEFT_WRIST);
            disable(table, PlayerBodyPart.WAIST, PlayerBodyPart.LEFT_HIP);
            disable(table, PlayerBodyPart.LEFT_HIP, PlayerBodyPart.LEFT_SHIN);
            return table;
        }

        private static void disable(GroupFilterTable table, PlayerBodyPart a, PlayerBodyPart b) {
            table.disableCollision(a.ordinal(), b.ordinal());
        }
    }

    private boolean modifyingAllowed = true;

    @Getter
    private volatile UUID associatedPlayerId;

    @Getter
    private volatile PlayerBodyPart bodyPart;

    @Getter
    private volatile Vec3 size;

    private volatile int collisionGroup;

    private volatile Vec3 trackingOffset;

    @Getter
    private volatile Vec3 grabPoint;

    @Getter
    private volatile float scale;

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
                ConstCollisionGroup collisionGroup = new CollisionGroup(CollisionFilter.TABLE, playerRigidBody.collisionGroup, playerRigidBody.bodyPart.ordinal());
                MassProperties massProperties = new MassProperties();
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Dynamic);
            bcs.setObjectLayer(ObjectLayer.MOVING.getValue());
            bcs.setCollisionGroup(collisionGroup);
            massProperties.setMass(getMass(playerRigidBody.bodyPart));
            bcs.setMassPropertiesOverride(massProperties);
            bcs.setOverrideMassProperties(EOverrideMassProperties.CalculateInertia);
            return factory.create(shapeSettings, bcs);
        }
    }

    /**
     * @return the mass in kg, as the boxes would have a head heavier than the torso with a uniform density
     */
    private static float getMass(PlayerBodyPart bodyPart) {
        return switch (bodyPart) {
            case HEAD -> 5f;
            case WAIST -> 34f;
            case RIGHT_SHOULDER, LEFT_SHOULDER -> 2f;
            case RIGHT_FOREARM, LEFT_FOREARM -> 1.5f;
            // The hands follow the controllers and pull the arm behind them, so they are not lighter than it
            case RIGHT_WRIST, LEFT_WRIST -> 2f;
            case RIGHT_HIP, LEFT_HIP -> 7f;
            case RIGHT_SHIN, LEFT_SHIN -> 4f;
        };
    }

    public void init(Player associatedPlayer, PlayerBodyPart bodyPart, Vec3 size, int collisionGroup, Vec3 trackingOffset, Vec3 grabPoint, float scale) {
        if (!modifyingAllowed) {
            return;
        }

        this.associatedPlayerId = associatedPlayer.getUUID();
        this.bodyPart = bodyPart;
        this.size = size;
        this.collisionGroup = collisionGroup;
        this.trackingOffset = trackingOffset;
        this.grabPoint = grabPoint;
        this.scale = scale;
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

        RVec3Arg targetBodyPosition = Op.plus(target.getPosition(), Op.star(target.getRotation(), trackingOffset));

        // todo: this is some crazy bs that I will work on after testing
        if (bodyPart == PlayerBodyPart.HEAD) {
            targetBodyPosition = Op.plus(targetBodyPosition, new Vec3(0f, 0.15f, 0f));
        }

        // Works on dynamic bodies too: sets velocities that reach the target in deltaTime
        world.getJoltBridge().getBodyInterface().moveKinematic(
                world.getBodyManager().getJoltBodyId(this),
                targetBodyPosition,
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
        buf.writeFloat(playerRigidBody.scale);
    }

    public static void readData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerRigidBody playerRigidBody)) {
            return;
        }

        playerRigidBody.associatedPlayerId = buf.readUUID();
        playerRigidBody.bodyPart = buf.readEnum(PlayerBodyPart.class);
        playerRigidBody.size = InteractivityCodecs.readVec3(buf);
        playerRigidBody.scale = buf.readFloat();
    }
}
