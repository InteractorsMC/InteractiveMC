/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.init.registry;

import net.timtaran.interactivemc.body.duck.TestDuckRigidBody;
import net.timtaran.interactivemc.body.duck.TestDuckRigidBodyRenderer;
import net.timtaran.interactivemc.body.player.physics.AbstractPlayerBodyPartRigidBody;
import net.timtaran.interactivemc.body.player.physics.PlayerBodyPartGhostRigidBody;
import net.timtaran.interactivemc.body.player.physics.PlayerBodyPartRigidBody;
import net.timtaran.interactivemc.body.player.renderer.PlayerBodyPartGhostRenderer;
import net.timtaran.interactivemc.body.player.renderer.PlayerBodyPartRenderer;
import net.timtaran.interactivemc.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.client.physics.render.BodyRendererRegistry;
import org.clwn.interactivity.api.physics.behavior.*;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.BodyTypeRegistry;

/**
 * Registry for physics body types used in the mod.
 * <p>
 * This class registers body types and their associated client-side renderers.
 *
 * @author timtaran
 */
public class BodyRegistry {
    /**
     * The dynamic rigid body type for player body parts (head, hands, etc.).
     */
    public static BodyType<PlayerBodyPartRigidBody> PLAYER_BODY_PART;

    /**
     * The ghost (kinematic) rigid body type for player body parts, used to track VR controller positions.
     */
    public static BodyType<PlayerBodyPartGhostRigidBody> PLAYER_BODY_PART_GHOST;

    public static BodyType<TestDuckRigidBody> TEST_DUCK;

    /**
     * Registers all body types.
     */
    public static void register() {
        BodyTypeRegistry registry = InteractivityAPI.getInstance().getBodyTypeRegistry();

        PLAYER_BODY_PART = registry.registerBodyType(
                InteractiveMCIdentifier.get("player_body_part"),
                PlayerBodyPartRigidBody.class,
                PlayerBodyPartRigidBody::new,
                builder -> builder.addBehaviors(
                        new RigidBehavior(PlayerBodyPartRigidBody::createJoltBody),
                        new DataSyncBehavior(AbstractPlayerBodyPartRigidBody::writeData, AbstractPlayerBodyPartRigidBody::readData)
                )
        );

        PLAYER_BODY_PART_GHOST = registry.registerBodyType(
                InteractiveMCIdentifier.get("player_ghost_body_part"),
                PlayerBodyPartGhostRigidBody.class,
                PlayerBodyPartGhostRigidBody::new,
                builder -> builder.addBehaviors(
                        new RigidBehavior(PlayerBodyPartGhostRigidBody::createJoltBody),
                        new EventListenerBehavior(),
                        new DataSyncBehavior(AbstractPlayerBodyPartRigidBody::writeData, AbstractPlayerBodyPartRigidBody::readData)
                )
        );

        TEST_DUCK = registry.registerBodyType(
                InteractiveMCIdentifier.get("test_duck"),
                TestDuckRigidBody.class,
                TestDuckRigidBody::new,
                builder -> builder.addBehaviors(
                        new RigidBehavior(TestDuckRigidBody::createJoltBody),
                        new PersistenceBehavior(),
                        new SummonableBehavior()
                )
        );
    }

    /**
     * Registers client-side renderers for body types.
     */
    public static void registerClient() {
        BodyRendererRegistry registry = InteractivityClientAPI.getInstance().getBodyRendererRegistry();

        registry.register(PLAYER_BODY_PART, new PlayerBodyPartRenderer());
        registry.register(PLAYER_BODY_PART_GHOST, new PlayerBodyPartGhostRenderer());
        registry.register(TEST_DUCK, new TestDuckRigidBodyRenderer());
    }
}
