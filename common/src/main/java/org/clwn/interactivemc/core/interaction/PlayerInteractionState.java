/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.interaction.GrabPoint;
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

@Getter
public class PlayerInteractionState {
    private final PlayerBody playerBody;

    private final Map<PlayerBodyPart, BodyPartData> bodyPartData = new EnumMap<>(PlayerBodyPart.class);

    public PlayerInteractionState(PlayerBody playerBody) {
        this.playerBody = playerBody;

        for (PlayerBodyPart bodyPart : PlayerBodyPart.values()) {
            bodyPartData.put(bodyPart, new BodyPartData(TriggerState.RELEASE, null, null, null, false));
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class BodyPartData {
        private TriggerState triggerState;

        /**
         * Grabbed body.
         * {@code null} if not grabbing anything.
         */
        private @Nullable Body grabbedBody;

        private @Nullable GrabPoint grabPoint;

        /**
         * Constraint between grabbed body and player body.
         * {@code null} if remote pull and not mounted.
         */
        @Setter
        private @Nullable Constraint<?> constraint;

        /**
         * If body should pull to player.
         */
        @Setter
        private boolean retracting;

        public void resetGrab() {
            this.grabbedBody = null;
            this.grabPoint = null;
            this.constraint = null;
            this.retracting = false;
        }
    }

}
