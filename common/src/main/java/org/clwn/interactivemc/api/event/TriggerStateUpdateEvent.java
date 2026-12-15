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
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivity.api.event.CustomEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;

public class TriggerStateUpdateEvent extends BodyPartEvent implements CustomEvent {
    @Getter
    private final TriggerState triggerState;

    public TriggerStateUpdateEvent(PhysicsWorld physicsWorld, Body body, Player player, PlayerAvatarPart bodyPart, TriggerState triggerState) {
        super(physicsWorld, body, player, bodyPart);
        this.triggerState = triggerState;
    }
}
