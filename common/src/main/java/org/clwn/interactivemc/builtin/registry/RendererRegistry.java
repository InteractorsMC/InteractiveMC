/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.registry;

import org.clwn.interactivemc.builtin.client.body.DefaultPlayerBodyRenderer;
import org.clwn.interactivity.api.client.physics.render.RegisterBodyRenderersEvent;
import org.clwn.interactivity.api.event.SubscribeEvent;

public class RendererRegistry {
    @SubscribeEvent
    public static void onRegisterRenderers(RegisterBodyRenderersEvent event) {
        event.register(
                BodyRegistry.DEFAULT_PLAYER_BODY,
                new DefaultPlayerBodyRenderer()
        );
    }
}
