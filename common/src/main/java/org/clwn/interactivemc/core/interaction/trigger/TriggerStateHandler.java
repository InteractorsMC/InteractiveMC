/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction.trigger;

import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.event.TriggerStateUpdateEvent;
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.world.SimulatedPhysicsWorld;

public class TriggerStateHandler {
    public static void onTriggerState(SimulatedPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart, Body grabbedBody, TriggerState triggerState) {
        InteractivityAPI.getInstance().getEventBus().publishEvent(
                new TriggerStateUpdateEvent(physicsWorld, grabbedBody, player, bodyPart, triggerState)
        );
    }
}
