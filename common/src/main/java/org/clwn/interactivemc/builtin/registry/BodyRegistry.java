/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.registry;

import org.clwn.interactivemc.builtin.body.DefaultPlayerAvatarBody;
import org.clwn.interactivemc.builtin.body.WristTargetBody;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.behavior.DataSyncBehavior;
import org.clwn.interactivity.api.physics.behavior.EventListenerBehavior;
import org.clwn.interactivity.api.physics.behavior.RigidBehavior;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RegisterBodyTypesEvent;

public class BodyRegistry {
    public static BodyType<DefaultPlayerAvatarBody> DEFAULT_PLAYER_BODY;
    public static BodyType<WristTargetBody> DEFAULT_WRIST_TARGET;

    @SubscribeEvent
    public static void onRegisterBodyTypes(RegisterBodyTypesEvent event) {
        DEFAULT_PLAYER_BODY = event.register(
                InteractiveMC.id("default_body"),
                DefaultPlayerAvatarBody.class,
                DefaultPlayerAvatarBody::new,
                b -> b
                        .addBehavior(new RigidBehavior(DefaultPlayerAvatarBody::createJoltBody))
                        .addBehavior(new DataSyncBehavior(DefaultPlayerAvatarBody::writeData, DefaultPlayerAvatarBody::readData))
                        .addBehavior(new EventListenerBehavior(false))
        );
        DEFAULT_WRIST_TARGET = event.register(
                InteractiveMC.id("default_wrist_target"),
                WristTargetBody.class,
                WristTargetBody::new,
                b -> b.addBehavior(new RigidBehavior(WristTargetBody::createJoltBody))
        );
    }
}
