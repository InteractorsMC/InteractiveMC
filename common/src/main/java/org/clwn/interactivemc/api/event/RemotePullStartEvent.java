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
import org.clwn.interactivity.api.event.CustomEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

/**
 * Called before starting remote pull of a body to the player.
 */
public class RemotePullStartEvent extends BodyPartEvent implements CustomEvent {
    @Getter
    @Setter
    protected boolean canceled;

    public RemotePullStartEvent(PhysicsWorld physicsWorld, Body body, Player player, PlayerAvatarPart bodyPart) {
        super(physicsWorld, body, player, bodyPart);
    }
}
