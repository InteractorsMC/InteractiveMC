/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 *
 * Copyright (c) 2025 timtaran
 */
package net.timtaran.interactivemc.init.registry;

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
