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
import lombok.Setter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarBody;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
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

public class DefaultPlayerAvatarBody extends Body implements PlayerAvatarBody {
    /**
     * Jolt ignores collisions inside a group when the filters differ, so every body has to use this same instance.
     * It is in a holder because the natives are not loaded yet when this class is.
     */
    private static final class CollisionFilter {
        static final GroupFilterTable TABLE = createTable();

        // todo: use body pair ignore
        private static GroupFilterTable createTable() {
            GroupFilterTable table = new GroupFilterTable(PlayerAvatarPart.values().length);
            // Only the parts connected with a joint go through each other
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.RIGHT_SHOULDER, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.LEFT_SHOULDER, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.RIGHT_FOREARM, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.LEFT_FOREARM, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.RIGHT_WRIST, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.LEFT_WRIST, PlayerAvatarPart.HEAD);
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.RIGHT_SHOULDER);
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.RIGHT_FOREARM);
            disable(table, PlayerAvatarPart.RIGHT_SHOULDER, PlayerAvatarPart.RIGHT_FOREARM);
            disable(table, PlayerAvatarPart.RIGHT_FOREARM, PlayerAvatarPart.RIGHT_WRIST);
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.RIGHT_HIP);
            disable(table, PlayerAvatarPart.RIGHT_HIP, PlayerAvatarPart.RIGHT_SHIN);
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.LEFT_SHOULDER);
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.LEFT_FOREARM);
            disable(table, PlayerAvatarPart.LEFT_SHOULDER, PlayerAvatarPart.LEFT_FOREARM);
            disable(table, PlayerAvatarPart.LEFT_FOREARM, PlayerAvatarPart.LEFT_WRIST);
            disable(table, PlayerAvatarPart.WAIST, PlayerAvatarPart.LEFT_HIP);
            disable(table, PlayerAvatarPart.LEFT_HIP, PlayerAvatarPart.LEFT_SHIN);
            return table;
        }

        private static void disable(GroupFilterTable table, PlayerAvatarPart a, PlayerAvatarPart b) {
            table.disableCollision(a.ordinal(), b.ordinal());
        }
    }

    private boolean modifyingAllowed = true;

    @Getter
    private volatile UUID playerId;

    @Getter
    private volatile PlayerAvatarPart avatarPart;

    @Getter
    private volatile Vec3 size;

    private volatile int collisionGroup;

    @Getter
    private volatile Vec3 trackingOffset;

    @Getter
    private volatile Vec3 grabPoint;

    @Getter
    private volatile float scale;

    @Getter
    private volatile VRBodyPartData trackingTarget;

    @Setter
    private volatile @Nullable Runnable ikSolver;

    @Setter
    private volatile @Nullable WristDrive wristDrive;

    public DefaultPlayerAvatarBody(BodyType<? extends Body> type, PhysicsWorld physicsWorld, UUID uuid) {
        super(type, physicsWorld, uuid);
    }

    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        if (!(body instanceof DefaultPlayerAvatarBody playerRigidBody)) {
            return Jolt.cInvalidBodyId;
        }

        playerRigidBody.modifyingAllowed = false;

        try (
                ShapeSettings shapeSettings = new BoxShapeSettings(
                        new Vec3(playerRigidBody.size.getX() / 2, playerRigidBody.size.getY() / 2, playerRigidBody.size.getZ() / 2)
                );
                ConstCollisionGroup collisionGroup = new CollisionGroup(CollisionFilter.TABLE, playerRigidBody.collisionGroup, playerRigidBody.avatarPart.ordinal());
                MassProperties massProperties = new MassProperties();
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Dynamic);
            bcs.setObjectLayer(ObjectLayer.MOVING.getValue());
            bcs.setCollisionGroup(collisionGroup);
            massProperties.setMass(getMass(playerRigidBody.avatarPart));
            bcs.setMassPropertiesOverride(massProperties);
            bcs.setOverrideMassProperties(EOverrideMassProperties.CalculateInertia);
            if (playerRigidBody.avatarPart == PlayerAvatarPart.RIGHT_WRIST || playerRigidBody.avatarPart == PlayerAvatarPart.LEFT_WRIST) {
                bcs.setInertiaMultiplier(10f);
            }
            return factory.create(shapeSettings, bcs);
        }
    }

    /**
     * @return the mass in kg, as the boxes would have a head heavier than the torso with a uniform density
     */
    private static float getMass(PlayerAvatarPart avatarPart) {
        return switch (avatarPart) {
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

    public void init(Player player, PlayerAvatarPart avatarPart, Vec3 size, int collisionGroup, Vec3 trackingOffset, Vec3 grabPoint, float scale) {
        if (!modifyingAllowed) {
            return;
        }

        this.playerId = player.getUUID();
        this.avatarPart = avatarPart;
        this.size = size;
        this.collisionGroup = collisionGroup;
        this.trackingOffset = trackingOffset;
        this.grabPoint = grabPoint;
        this.scale = scale;
        // setSize will be called before body instantiation and sync, so data sync is not needed here
    }

    /**
     * @param trackingTarget the pose this body moves to every physics tick, {@code null} to leave it to the joints
     */
    public void setTrackingTarget(@Nullable VRBodyPartData trackingTarget) {
        this.trackingTarget = trackingTarget;
    }

    public RVec3Arg getTargetBodyPosition(VRBodyPartData target) {
        RVec3Arg targetBodyPosition = Op.plus(target.getPosition(), Op.star(target.getRotation(), trackingOffset));

        // todo: this is some crazy bs that I will work on after testing
        if (avatarPart == PlayerAvatarPart.HEAD) {
            targetBodyPosition = Op.plus(targetBodyPosition, new Vec3(0f, 0.15f, 0f));
        }
        return targetBodyPosition;
    }

    @SubscribeEvent
    public void onPrePhysicsTick(PhysicsTickEvent.PreTick event) {
        if (!(event.getPhysicsWorld() instanceof ServerPhysicsWorld world)) {
            return;
        }

        applyTrackingData(world, event.getDeltaTime());

        Runnable ikSolver = this.ikSolver;
        if (ikSolver != null) {
            ikSolver.run();
        }
    }

    private void applyTrackingData(ServerPhysicsWorld physicsWorld, float deltaTime) {
        VRBodyPartData target = this.trackingTarget;
        WristDrive wristDrive = this.wristDrive;

        if (target == null) {
            if (wristDrive != null) {
                wristDrive.release();
            }
            return;
        }

        if (wristDrive != null) {
            wristDrive.moveTo(
                    getTargetBodyPosition(target),
                    target.getRotation(),
                    deltaTime
            );
        }

        // Works on dynamic bodies too: sets velocities that reach the target in deltaTime
        physicsWorld.getJoltBridge().getBodyInterface().moveKinematic(
                physicsWorld.getBodyManager().getJoltBodyId(this),
                getTargetBodyPosition(target),
                target.getRotation(),
                deltaTime
        );
    }

    public static void writeData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerAvatarBody playerRigidBody)) {
            return;
        }

        buf.writeUUID(playerRigidBody.playerId);
        buf.writeEnum(playerRigidBody.avatarPart);
        InteractivityCodecs.writeVec3(buf, playerRigidBody.size);
        InteractivityCodecs.writeVec3(buf, playerRigidBody.trackingOffset);
        buf.writeFloat(playerRigidBody.scale);
    }

    public static void readData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerAvatarBody playerRigidBody)) {
            return;
        }

        playerRigidBody.playerId = buf.readUUID();
        playerRigidBody.avatarPart = buf.readEnum(PlayerAvatarPart.class);
        playerRigidBody.size = InteractivityCodecs.readVec3(buf);
        playerRigidBody.trackingOffset = InteractivityCodecs.readVec3(buf);
        playerRigidBody.scale = buf.readFloat();
    }
}
