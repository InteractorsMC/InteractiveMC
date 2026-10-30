/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.api.event;

import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivity.api.event.CustomEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.event.BodyEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

public class TriggerStateUpdateEvent extends BodyEvent implements CustomEvent {
    public TriggerStateUpdateEvent(PhysicsWorld physicsWorld, Body body, TriggerState triggerState) {
        super(physicsWorld, body);
    }
}
