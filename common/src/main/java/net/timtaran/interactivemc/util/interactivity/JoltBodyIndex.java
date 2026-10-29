/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.util.interactivity;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.event.BodyLifecycleEvent;
import org.clwn.interactivity.api.physics.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Maps Jolt body ids to the bodies of server physics worlds, the reverse of {@link org.clwn.interactivity.api.physics.body.BodyManager#getJoltBodyId}.
 * <p>
 * Must only be accessed from the physics thread of the world.
 * <p>
 * todo: remove once Interactivity provides a way to look up a body by its Jolt body id
 *
 * @author timtaran
 */
public final class JoltBodyIndex {
    private static final Map<ServerPhysicsWorld, Int2ObjectMap<Body>> BODIES = new ConcurrentHashMap<>();

    private JoltBodyIndex() {
    }

    @Nullable
    public static Body get(ServerPhysicsWorld world, int joltBodyId) {
        Int2ObjectMap<Body> bodies = BODIES.get(world);
        return bodies == null ? null : bodies.get(joltBodyId);
    }

    @SubscribeEvent
    public static void onBodyAdded(BodyLifecycleEvent.BodyAddedEvent event) {
        if (event.getPhysicsWorld() instanceof ServerPhysicsWorld world) {
            Body body = event.getBody();
            BODIES.computeIfAbsent(world, w -> new Int2ObjectOpenHashMap<>()).put(world.getBodyManager().getJoltBodyId(body), body);
        }
    }

    @SubscribeEvent
    public static void onBodyRemoved(BodyLifecycleEvent.BodyRemovedEvent event) {
        if (event.getPhysicsWorld() instanceof ServerPhysicsWorld world) {
            Int2ObjectMap<Body> bodies = BODIES.get(world);
            if (bodies != null) {
                Body body = event.getBody();
                bodies.remove(world.getBodyManager().getJoltBodyId(body), body);
            }
        }
    }
}
