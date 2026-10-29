/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.duck;

import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import net.minecraft.world.entity.player.Player;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import net.timtaran.interactivemc.body.player.interaction.TriggerState;
import net.timtaran.interactivemc.body.type.GrabPoint;
import net.timtaran.interactivemc.body.type.IGrabbable;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Test body for debugging grab and trigger interactions.
 */
public class TestDuckRigidBody extends Body implements IGrabbable {
    public static final float HALF_EXTENT = 0.2f;

    /**
     * @param type         the body type
     * @param physicsWorld the physics world
     * @param id           the unique identifier for this body
     */
    public TestDuckRigidBody(BodyType<? extends Body> type, PhysicsWorld physicsWorld, UUID id) {
        super(type, physicsWorld, id);
    }

    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        try (
                ShapeSettings shapeSettings = new BoxShapeSettings(new Vec3(HALF_EXTENT, HALF_EXTENT, HALF_EXTENT));
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Dynamic);
            bcs.setObjectLayer(ObjectLayer.MOVING.getValue());
            return factory.create(shapeSettings, bcs);
        }
    }

    @Override
    public @Nullable GrabPoint getGrabPoint(Player player, PlayerBodyPart bodyPart, RVec3Arg intersectionPoint, QuatArg rotationDifference) {
        return new GrabPoint(intersectionPoint, rotationDifference);
    }

    @Override
    public @Nullable GrabPoint getRemoteGrabPoint(Player player, PlayerBodyPart bodyPart, RVec3Arg intersectionPoint) {
        return new GrabPoint(intersectionPoint, new Quat());
    }

    @Override
    public void onTriggerStateUpdate(Player player, PlayerBodyPart bodyPart, TriggerState triggerState) {
        System.out.println("Trigger state update: " + triggerState);
    }

    @Override
    public void onGrab(Player player, Body grabberBody, PlayerBodyPart bodyPart, boolean isAttached) {
        System.out.println("on grab: " + isAttached);
    }

    @Override
    public boolean onPull(Player player, PlayerBodyPart bodyPart) {
        System.out.println("on pull");
        return IGrabbable.super.onPull(player, bodyPart);
    }

    @Override
    public void onRelease(Player player, Body grabberBody, PlayerBodyPart bodyPart, boolean isAttached) {
        System.out.println("on release");
    }

    @Override
    public boolean canRelease(Player player, PlayerBodyPart bodyPart) {
        System.out.println("can release");
        return IGrabbable.super.canRelease(player, bodyPart);
    }

    @Override
    public void onGrabClient(Player player, PlayerBodyPart bodyPart, boolean isAttached) {
        System.out.println("on grab client");
    }

    @Override
    public void onReleaseClient(Player player, PlayerBodyPart bodyPart, boolean isAttached) {
        System.out.println("on release client");
    }
}
