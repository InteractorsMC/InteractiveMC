/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api;

import org.clwn.interactivemc.api.body.PlayerAvatarManager;
import org.clwn.interactivemc.api.interaction.GrabManager;
import org.clwn.interactivemc.core.InteractiveMCApiImpl;

public interface InteractiveMCApi {
    static InteractiveMCApi getInstance() {
        return InteractiveMCApiImpl.INSTANCE;
    }

    PlayerAvatarManager getPlayerAvatarManager();

    GrabManager getGrabManager();
}
