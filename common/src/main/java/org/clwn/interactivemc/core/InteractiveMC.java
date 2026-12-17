/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core;

import com.mojang.logging.LogUtils;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.builtin.InteractiveMCBuiltin;
import org.clwn.interactivemc.core.client.InteractiveMCClient;
import org.clwn.interactivemc.core.config.InteractiveMCConfig;
import org.clwn.interactivemc.core.interaction.PlayerInteractionManager;
import org.clwn.interactivemc.core.network.PacketRegistry;
import org.clwn.interactivemc.core.util.platform.Services;
import org.slf4j.Logger;

public class InteractiveMC {
    public static final String MOD_ID = "interactivemc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        MidnightConfig.init(MOD_ID, InteractiveMCConfig.class);

        if (Services.PLATFORM.isClientEnvironment()) {
            InteractiveMCClient.init();
        }

        PacketRegistry.registerPackets();

        InteractiveMCBuiltin.init();

        VRProvider.CURRENT_VR_PROVIDER.getDataProvider().init();

        PlayerInteractionManager.INSTANCE.init();
    }

    /**
     * Returns a {@link ResourceLocation} with the given path and mod_id namespace.
     *
     * @param path The path of the resource location.
     * @return The generated resource location.
     */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /**
     * Generates a translation key for the given category and path.
     * The returned key is in the format "mod_id.path".
     *
     * @param path     The path of the translation key.
     * @return The generated translation key.
     */
    public static String translationKey(String path) {
        return "%s.%s".formatted(MOD_ID, path);
    }

    public static Component translation(String path) {
        return Component.translatable(translationKey(path));
    }
}
