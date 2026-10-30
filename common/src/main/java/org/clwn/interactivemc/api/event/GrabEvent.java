/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.api.event;

import lombok.Getter;
import lombok.Setter;
import org.clwn.interactivemc.api.interaction.GrabPoint;
import org.clwn.interactivity.api.event.CustomEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.event.BodyEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

public abstract class GrabEvent extends BodyEvent implements CustomEvent {
    @Getter
    @Setter
    protected boolean canceled = false;

    @Getter
    protected GrabPoint grabPoint;

    public GrabEvent(PhysicsWorld physicsWorld, Body body, GrabPoint grabPoint) {
        super(physicsWorld, body);
        this.grabPoint = grabPoint;
    }

    public static final class InstantGrabEvent extends GrabEvent {
        public InstantGrabEvent(PhysicsWorld physicsWorld, Body body, GrabPoint grabPoint) {
            super(physicsWorld, body, grabPoint);
        }
    }

    public static final class RemoteGrabEvent extends GrabEvent {
        public RemoteGrabEvent(PhysicsWorld physicsWorld, Body body, GrabPoint grabPoint) {
            super(physicsWorld, body, grabPoint);
        }
    }

    public static final class RemotePullStartEvent extends GrabEvent {
        public RemotePullStartEvent(PhysicsWorld physicsWorld, Body body, GrabPoint grabPoint) {
            super(physicsWorld, body, grabPoint);
        }
    }
}
