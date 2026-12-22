/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction;

import com.github.stephengold.joltjni.SixDofConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.clwn.interactivemc.api.body.PlayerAvatar;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.interaction.GrabPoint;
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

@Getter
public class PlayerInteractionState {
    private final PlayerAvatar<?> playerAvatar;

    private final Map<PlayerAvatarPart, AvatarPartData> bodyPartData = new EnumMap<>(PlayerAvatarPart.class);

    public PlayerInteractionState(PlayerAvatar<?> playerAvatar) {
        this.playerAvatar = playerAvatar;

        for (PlayerAvatarPart bodyPart : PlayerAvatarPart.values()) {
            bodyPartData.put(bodyPart, new AvatarPartData(TriggerState.RELEASE, null, null, null, false, false));
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class AvatarPartData {
        private TriggerState triggerState;

        /**
         * Grabbed body.
         * {@code null} if not grabbing anything.
         */
        private @Nullable Body grabbedBody;

        private @Nullable GrabPoint grabPoint;

        /**
         * Constraint between grabbed body and player body.
         * Disabled if remote pull and not mounted.
         */
        @Setter
        private @Nullable Constraint<SixDofConstraint> constraint;

        @Setter
        private boolean attached;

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
