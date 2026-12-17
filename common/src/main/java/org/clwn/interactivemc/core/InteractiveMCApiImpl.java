/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core;

import org.clwn.interactivemc.api.InteractiveMCApi;
import org.clwn.interactivemc.api.body.PlayerAvatarManager;
import org.clwn.interactivemc.api.interaction.GrabManager;
import org.clwn.interactivemc.core.body.PlayerAvatarManagerImpl;
import org.clwn.interactivemc.core.interaction.PlayerInteractionManager;

public final class InteractiveMCApiImpl implements InteractiveMCApi {
    public static final InteractiveMCApiImpl INSTANCE = new InteractiveMCApiImpl();

    private InteractiveMCApiImpl() {

    }

    @Override
    public PlayerAvatarManager getPlayerAvatarManager() {
        return PlayerAvatarManagerImpl.INSTANCE;
    }

    @Override
    public GrabManager getGrabManager() {
        return PlayerInteractionManager.INSTANCE;
    }
}
