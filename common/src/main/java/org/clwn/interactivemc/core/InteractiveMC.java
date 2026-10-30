/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core;

import com.mojang.logging.LogUtils;
import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.builtin.InteractiveMCBuiltin;
import org.clwn.interactivemc.core.client.InteractiveMCClient;
import org.clwn.interactivemc.core.util.platform.Services;
import org.slf4j.Logger;

import java.util.ServiceLoader;

public class InteractiveMC {
    public static final String MOD_ID = "interactivemc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        ServiceLoader
                .load(VRProvider.class)
                .stream()
                .forEach(
                        (provider) -> System.out.println(provider.get())
                );
        VRProvider.CURRENT_VR_PROVIDER.getDataProvider().init();
        if (Services.PLATFORM.isClientEnvironment()) {
            InteractiveMCClient.init();
        }

        InteractiveMCBuiltin.init();
    }
}
