/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.util.interactivity;

import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.client.physics.ClientPhysicsPipeline;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.util.math.Vec3d;
import org.clwn.interactivity.core.client.physics.world.ClientPhysicsWorldInternal;
import org.clwn.interactivity.core.physics.body.AbstractBodyManager;
import org.clwn.interactivity.core.physics.body.store.AbstractBodyDataStore;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Client-side helpers for accessing bodies of the current client physics world.
 * <p>
 * todo: Interactivity has no public API for looking up client bodies yet, so its internals are used here.
 */
public class InteractivityClientUtils {
    private InteractivityClientUtils() {
    }

    @Nullable
    private static AbstractBodyManager getBodyManager() {
        ClientPhysicsPipeline pipeline = InteractivityClientAPI.getInstance().getClientPhysicsPipeline();
        if (pipeline == null)
            return null;

        if (!(pipeline.getCurrentPhysicsWorld() instanceof ClientPhysicsWorldInternal physicsWorld))
            return null;

        return physicsWorld.getBodyManager();
    }

    @Nullable
    public static Body getBody(UUID id) {
        AbstractBodyManager bodyManager = getBodyManager();
        return bodyManager == null ? null : bodyManager.getBody(id);
    }

    public static List<Body> bodiesAround(double x, double y, double z, double radius) {
        List<Body> result = new ArrayList<>();

        AbstractBodyManager bodyManager = getBodyManager();
        if (bodyManager == null)
            return result;

        double squaredRadius = radius * radius;

        AbstractBodyDataStore store = bodyManager.getBodyDataStore();
        Body[] bodies = store.getPhysicsStateContainer().bodies;

        for (int i = 0; i < store.getSlotCount(); i++) {
            Body body = bodies[i];
            if (body == null)
                continue;

            Vec3d bodyPosition = body.getPosition();

            double xdif, ydif, zdif;

            xdif = (bodyPosition.getX() - x);
            ydif = (bodyPosition.getY() - y);
            zdif = (bodyPosition.getZ() - z);

            if ((xdif * xdif + ydif * ydif + zdif * zdif) < squaredRadius)
                result.add(body);
        }

        return result;
    }
}
