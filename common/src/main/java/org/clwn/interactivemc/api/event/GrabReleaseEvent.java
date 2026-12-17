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
 * Called before the grabbed body is released.
 */
public class GrabReleaseEvent extends BodyPartEvent implements CustomEvent {
    /**
     * Keeps the body grabbed.
     */
    @Getter
    @Setter
    protected boolean canceled;

    public GrabReleaseEvent(PhysicsWorld physicsWorld, Body body, Player player, PlayerAvatarPart avatarPart) {
        super(physicsWorld, body, player, avatarPart);
    }
}
