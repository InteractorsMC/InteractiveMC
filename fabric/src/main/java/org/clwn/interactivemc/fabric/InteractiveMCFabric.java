/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package org.clwn.interactivemc.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.DedicatedServerModInitializer;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.fabric.event.EventNotifierFabric;

/**
 * Fabric mod entry point for InteractiveMC.
 * <p>
 * The mod is initialized from the side specific entrypoints, as Fabric invokes them after the main entrypoints
 * of all mods, so Interactivity is already initialized at this point.
 * </p>
 *
 * @author timtaran
 */
public final class InteractiveMCFabric implements ClientModInitializer, DedicatedServerModInitializer {
    @Override
    public void onInitializeClient() {
        init();
    }

    @Override
    public void onInitializeServer() {
        init();
    }

    private static void init() {
        EventNotifierFabric.registerEvents();

        InteractiveMC.init();
    }
}
