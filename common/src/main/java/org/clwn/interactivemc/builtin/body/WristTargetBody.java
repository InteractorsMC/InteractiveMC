/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.BodyCreationSettings;
import com.github.stephengold.joltjni.EmptyShapeSettings;
import com.github.stephengold.joltjni.Jolt;
import com.github.stephengold.joltjni.ShapeSettings;
import com.github.stephengold.joltjni.enumerate.EActivation;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;

import java.util.UUID;

/**
 * Invisible kinematic body at the tracked pose of a hand, which {@link WristDrive} pulls the hand to.
 * Its shape is empty, so nothing collides with it and no query finds it.
 */
public class WristTargetBody extends Body {
    public WristTargetBody(BodyType<? extends Body> type, PhysicsWorld physicsWorld, UUID uuid) {
        super(type, physicsWorld, uuid);
    }

    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        if (!(body.getPhysicsWorld() instanceof ServerPhysicsWorld world)) {
            return Jolt.cInvalidBodyId;
        }

        try (
                ShapeSettings shapeSettings = new EmptyShapeSettings();
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setObjectLayer(ObjectLayer.GHOST.getValue());
            int bodyId = factory.create(shapeSettings, bcs);
            world.getJoltBridge().getBodyInterface().setMotionType(bodyId, EMotionType.Kinematic, EActivation.Activate);
            return bodyId;
        }
    }
}
