/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.client.interaction;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivity.api.physics.body.Body;

import java.util.EnumMap;
import java.util.Map;

public class ClientPlayerInteractionManager {
    @Getter
    @Setter
    @AllArgsConstructor
    public static class State {
        Body body;
        Body grabbedBody;

        public void reset() {
            this.body = null;
            this.grabbedBody = null;
        }
    }
    private static final Map<PlayerAvatarPart, State> partData = new EnumMap<>(PlayerAvatarPart.class);

    static {
        for (PlayerAvatarPart part : PlayerAvatarPart.values()) {
            partData.put(part, new State(null, null));
        }
    }

    public static State getState(PlayerAvatarPart part) {
        return partData.get(part);
    }

    public static void onGrabResult(PlayerAvatarPart part, Body grabbedBody) {
        State state = partData.get(part);
        if (state != null) {
            state.setGrabbedBody(grabbedBody);
        }
    }
}
