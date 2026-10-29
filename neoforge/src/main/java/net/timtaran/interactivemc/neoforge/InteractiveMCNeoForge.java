/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.neoforge;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.timtaran.interactivemc.init.InteractiveMC;
import net.timtaran.interactivemc.neoforge.event.EventNotifierNeoforge;
import net.timtaran.interactivemc.util.platform.Services;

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
