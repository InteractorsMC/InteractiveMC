/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.registry;

import org.clwn.interactivemc.builtin.body.DefaultPlayerRigidBody;
import org.clwn.interactivemc.core.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.behavior.DataSyncBehavior;
import org.clwn.interactivity.api.physics.behavior.EventListenerBehavior;
import org.clwn.interactivity.api.physics.behavior.RigidBehavior;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RegisterBodyTypesEvent;

public class BodyRegistry {
    public static BodyType<DefaultPlayerRigidBody> DEFAULT_PLAYER_BODY;

    @SubscribeEvent
    public static void onRegisterBodyTypes(RegisterBodyTypesEvent event) {
        DEFAULT_PLAYER_BODY = event.register(
                InteractiveMCIdentifier.get("default_body"),
                DefaultPlayerRigidBody.class,
                DefaultPlayerRigidBody::new,
                b -> b
                        .addBehavior(new RigidBehavior(DefaultPlayerRigidBody::createJoltBody))
                        .addBehavior(new DataSyncBehavior(DefaultPlayerRigidBody::writeData, DefaultPlayerRigidBody::readData))
                        .addBehavior(new EventListenerBehavior(false))
        );
    }
}
