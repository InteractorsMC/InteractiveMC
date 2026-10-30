/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.config;

import eu.midnightdust.lib.config.MidnightConfig;

/**
 * The main config class for the mod.
 * <p>
 * Config screens are created with {@link MidnightConfig#getScreen}.
 *
 * @author timtaran
 */
public class InteractiveMCConfig extends MidnightConfig {
    public static final String CLIENT = "client";

    @Entry(category = CLIENT)
    public static String testValue = "halo";
}
