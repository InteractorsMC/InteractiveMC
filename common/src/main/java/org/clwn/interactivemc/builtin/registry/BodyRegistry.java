/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.registry;

import org.clwn.interactivemc.builtin.body.DefaultPlayerBodyRenderer;
import org.clwn.interactivemc.builtin.body.DefaultPlayerRigidBody;
import org.clwn.interactivemc.core.util.InteractiveMCIdentifier;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.physics.behavior.DataSyncBehavior;
import org.clwn.interactivity.api.physics.behavior.EventListenerBehavior;
import org.clwn.interactivity.api.physics.behavior.RigidBehavior;
import org.clwn.interactivity.api.physics.body.BodyType;

public class BodyRegistry {
    public static BodyType<DefaultPlayerRigidBody> DEFAULT_PLAYER_BODY;

    public static void register() {
        DEFAULT_PLAYER_BODY = InteractivityAPI.getInstance().getBodyTypeRegistry().registerBodyType(
                InteractiveMCIdentifier.get("default_body"),
                DefaultPlayerRigidBody.class,
                DefaultPlayerRigidBody::new,
                b -> b
                        .addBehavior(new RigidBehavior(DefaultPlayerRigidBody::createJoltBody))
                        .addBehavior(new DataSyncBehavior(DefaultPlayerRigidBody::writeData, DefaultPlayerRigidBody::readData))
                        .addBehavior(new EventListenerBehavior(false))
        );

        InteractivityClientAPI.getInstance().getBodyRendererRegistry().register(
                DEFAULT_PLAYER_BODY,
                 new DefaultPlayerBodyRenderer()
        );
    }
}
