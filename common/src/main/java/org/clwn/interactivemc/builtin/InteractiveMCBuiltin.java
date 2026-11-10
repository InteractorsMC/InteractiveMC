/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin;

import org.clwn.interactivemc.builtin.registry.BodyRegistry;
import org.clwn.interactivemc.builtin.registry.RendererRegistry;
import org.clwn.interactivemc.core.util.platform.Services;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.event.EventBus;

public class InteractiveMCBuiltin {
    public static void init() {
        EventBus eventBus = InteractivityAPI.getInstance().getEventBus();

        eventBus.registerListener(BodyRegistry.class, false);

        if (Services.PLATFORM.isClientEnvironment()) {
           eventBus.registerListener(RendererRegistry.class, false);
        }
    }
}
