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
import com.github.stephengold.joltjni.readonly.ConstCollisionGroup;
import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

import java.util.UUID;

public class DefaultPlayerRigidBody extends Body {
    private boolean modifyingAllowed = true;

    @Getter
    private volatile Vec3 size;

    private volatile int collisionSubGroup;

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

    public void init(Vec3 size, int collisionSubGroup) {
        if (!modifyingAllowed) {
            return;
        }

        this.size = size;
        this.collisionSubGroup = collisionSubGroup;
        // setSize will be called before body instantination and sync, so data sync is not needed here
    }

    public static void writeData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerRigidBody playerRigidBody)) {
            return;
        }

        buf.writeFloat(playerRigidBody.size.getX());
        buf.writeFloat(playerRigidBody.size.getY());
        buf.writeFloat(playerRigidBody.size.getZ());
    }

    public static void readData(Body body, FriendlyByteBuf buf) {
        if (!(body instanceof DefaultPlayerRigidBody playerRigidBody)) {
            return;
        }

        playerRigidBody.size = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
    }
}
