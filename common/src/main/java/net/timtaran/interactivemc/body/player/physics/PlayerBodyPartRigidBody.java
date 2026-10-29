/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.physics;

import com.github.stephengold.joltjni.BodyCreationSettings;
import com.github.stephengold.joltjni.BoxShapeSettings;
import com.github.stephengold.joltjni.ShapeSettings;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

import java.util.UUID;

/**
 * A dynamic rigid body representing a player's body part (head, hands, etc.).
 *
 * @author timtaran
 */
public class PlayerBodyPartRigidBody extends AbstractPlayerBodyPartRigidBody {
    /**
     * @param type  the body type
     * @param world the physics world
     * @param id    the unique identifier for this body
     */
    public PlayerBodyPartRigidBody(BodyType<? extends Body> type, PhysicsWorld world, UUID id) {
        super(type, world, id);
    }

    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        try (
                ShapeSettings shapeSettings = new BoxShapeSettings(((PlayerBodyPartRigidBody) body).getHalfExtents());
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Dynamic);
            bcs.setObjectLayer(ObjectLayer.MOVING.getValue());
            return factory.create(shapeSettings, bcs);
        }
    }
}
