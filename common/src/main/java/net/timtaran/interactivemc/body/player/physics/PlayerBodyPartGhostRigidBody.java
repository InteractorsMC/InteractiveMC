/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.physics;

import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EActivation;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import net.timtaran.interactivemc.body.player.data.PlayerData;
import net.timtaran.interactivemc.body.player.store.PlayerBodyDataStore;
import net.timtaran.interactivemc.util.PlayerBodyPartTransforms;
import net.timtaran.interactivemc.util.vr.data.VRBodyPartData;
import net.timtaran.interactivemc.util.vr.data.VRPose;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.event.BodyLifecycleEvent;
import org.clwn.interactivity.api.physics.event.PhysicsTickEvent;
import org.clwn.interactivity.api.physics.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.util.math.Conversions;
import org.joml.Quaternionf;

import java.util.UUID;

/**
 * Kinematic ghost rigid body without any physics which will be used to be linked with dynamic rigid body via constraint.
 * <p>
 * This ghost body tracks the player's VR controller position and orientation, and is connected to the
 * dynamic body through a six-degree-of-freedom constraint.
 *
 * @author timtaran
 */
public class PlayerBodyPartGhostRigidBody extends AbstractPlayerBodyPartRigidBody {
    /**
     * @param type  the body type
     * @param world the physics world
     * @param id    the unique identifier for this body
     */
    public PlayerBodyPartGhostRigidBody(BodyType<? extends Body> type, PhysicsWorld world, UUID id) {
        super(type, world, id);
    }

    /**
     * Creates the Jolt physics body for this ghost rigid body.
     * <p>
     * The body is configured as kinematic (non-physics) and uses a ghost collision layer
     * to avoid collisions with other bodies.
     * </p>
     *
     * @param factory the rigid body factory
     * @return the Jolt body ID
     */
    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        try (
                ShapeSettings shapeSettings = new BoxShapeSettings(((PlayerBodyPartGhostRigidBody) body).getHalfExtents());
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Kinematic);
            bcs.setObjectLayer(ObjectLayer.GHOST.getValue());
            bcs.setAllowSleeping(false);
            return factory.create(shapeSettings, bcs);
        }
    }

    @SubscribeEvent
    public void onBodyAdded(BodyLifecycleEvent.BodyAddedEvent event) {
        // todo: remove once Interactivity respects the motion type of the body creation settings, currently every rigid body is created as dynamic
        if (event.getPhysicsWorld() instanceof ServerPhysicsWorld world) {
            world.getJoltBridge().getBodyInterface().setMotionType(world.getBodyManager().getJoltBodyId(this), EMotionType.Kinematic, EActivation.Activate);
        }
    }

    @SubscribeEvent
    public void onPrePhysicsTick(PhysicsTickEvent.PrePhysicsTickEvent event) {
        if (!(event.getPhysicsWorld() instanceof ServerPhysicsWorld world)) return;

        PlayerData playerData = PlayerBodyDataStore.playerData.get(getPlayerId());
        if (playerData == null) return;

        VRPose pose = playerData.getCurrentVrPose();
        // todo: predict pose on loss and use servertick data
        if (pose == null) return;

        PlayerBodyPart bodyPart = getBodyPart();

        VRBodyPartData bodyPartData = pose.getBodyPartData(bodyPart);
        if (bodyPartData == null) return;

        Quat rotation = Conversions.toJolt(new Quaternionf(bodyPartData.getRotation()));
        RVec3 position = PlayerBodyPartTransforms.getTrackingOffsetWorld(Conversions.toJolt(bodyPartData.getPos()), rotation, bodyPart, playerData.getPlayerScale());

        world.getJoltBridge().getBodyInterface().moveKinematic(
                world.getBodyManager().getJoltBodyId(this),
                position,
                rotation,
                event.getDeltaTime()
        );
    }
}
