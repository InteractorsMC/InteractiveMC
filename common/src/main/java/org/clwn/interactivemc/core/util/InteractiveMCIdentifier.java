/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.util;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.clwn.interactivemc.core.InteractiveMC;

/**
 * Utils for generating mod-specific identifiers.
 */
public class InteractiveMCIdentifier {

    /**
     * Generates a translation key for the given category and path.
     * The returned key is in the format "mod_id.path".
     *
     * @param path     The path of the translation key.
     * @return The generated translation key.
     */
    public static String getTranslationKey(String path) {
        return "%s.%s".formatted(InteractiveMC.MOD_ID, path);
    }

    public static Component getTranslation(String path) {
        return Component.translatable(getTranslationKey(path));
    }

    /**
     * Returns a {@link ResourceLocation} with the given path and mod_id namespace.
     *
     * @param path The path of the resource location.
     * @return The generated resource location.
     */
    public static ResourceLocation get(String path) {
        return ResourceLocation.fromNamespaceAndPath(InteractiveMC.MOD_ID, path);
    }
}
