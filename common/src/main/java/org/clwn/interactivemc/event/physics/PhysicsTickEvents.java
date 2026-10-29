/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package org.clwn.interactivemc.event.physics;

import org.clwn.interactivemc.body.player.PlayerBodyManager;
import org.clwn.interactivity.api.physics.event.PhysicsTickEvent;
import org.clwn.interactivity.api.physics.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;

/**
 * Forwards physics ticks of server physics worlds to their {@link PlayerBodyManager}.
 *
 * @author timtaran
 */
public class PhysicsTickEvents {
    private PhysicsTickEvents() {
    }

    @SubscribeEvent
    public static void onPrePhysicsTick(PhysicsTickEvent.PrePhysicsTickEvent event) {
        if (event.getPhysicsWorld() instanceof ServerPhysicsWorld world) {
            PlayerBodyManager.get(world).onPrePhysicsTick();
        }
    }

    @SubscribeEvent
    public static void onPostPhysicsTick(PhysicsTickEvent.PostPhysicsTickEvent event) {
        if (event.getPhysicsWorld() instanceof ServerPhysicsWorld world) {
            PlayerBodyManager.get(world).onPhysicsTick();
        }
    }
}
