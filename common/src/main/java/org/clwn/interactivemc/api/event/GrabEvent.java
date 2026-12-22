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
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.interaction.GrabPoint;
import org.clwn.interactivity.api.event.CustomEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

/**
 * Called before mounting grabbed body to body part.
 * <p>In remote pull, created constraint is disabled and will be activated after body move close enough to the hand.</p>
 * <p>
 *     Use this event to modify the grab point or cancel the grab.
 * </p>
 */
public class GrabEvent extends BodyPartEvent implements CustomEvent {
    @Getter
    @Setter
    protected boolean canceled;

    @Getter
    @Setter
    private GrabPoint grabPoint;

    @Getter
    private final boolean remote;

    public GrabEvent(PhysicsWorld physicsWorld, Body body, Player player, PlayerAvatarPart bodyPart, boolean remote, GrabPoint grabPoint) {
        super(physicsWorld, body, player, bodyPart);
        this.remote = remote;
        this.grabPoint = grabPoint;
    }
}
