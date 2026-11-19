/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.event;

import lombok.Getter;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivity.api.event.CustomEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.event.body.BodyEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

/**
 * {@link BodyEvent#getBody()} is currently grabbed body.
 */
public abstract class BodyPartEvent extends BodyEvent implements CustomEvent {
    @Getter
    private final Player player;

    @Getter
    private final PlayerBodyPart bodyPart;

    public BodyPartEvent(PhysicsWorld physicsWorld, Body body, Player player, PlayerBodyPart bodyPart) {
        super(physicsWorld, body);

        this.player = player;
        this.bodyPart = bodyPart;
    }
}
