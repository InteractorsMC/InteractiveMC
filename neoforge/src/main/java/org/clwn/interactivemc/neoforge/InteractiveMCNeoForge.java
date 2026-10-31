/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.neoforge;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.clwn.interactivemc.init.InteractiveMC;
import org.clwn.interactivemc.neoforge.event.EventNotifierNeoforge;
import org.clwn.interactivemc.util.platform.Services;

/**
 * NeoForge mod entry point for InteractiveMC.
 * <p>
 * This class initializes the mod during the NeoForge mod loading process.
 * Interactivity is loaded before (see {@code neoforge.mods.toml}), so it is already initialized at this point.
 * </p>
 *
 * @author timtaran
 */
@Mod(InteractiveMC.MOD_ID)
public final class InteractiveMCNeoForge {
    /**
     * Constructor called during NeoForge mod initialization.
     */
    public InteractiveMCNeoForge() {
        NeoForge.EVENT_BUS.register(EventNotifierNeoforge.class);

        InteractiveMC.onInit();
        if (Services.PLATFORM.isClientEnvironment()) {
            InteractiveMC.onClientInit();
        }
    }
}
