/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.timtaran.interactivemc.bridge.vr.visor.VisorVRPlayerDataProvider;
import net.timtaran.interactivemc.fabric.event.EventNotifierFabric;
import net.timtaran.interactivemc.init.InteractiveMC;
import net.timtaran.interactivemc.init.registry.ProviderRegistry;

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
        InteractiveMC.onClientInit();
    }

    @Override
    public void onInitializeServer() {
        init();
    }

    private static void init() {
        // Visor is only available on Fabric, so its provider is registered here.
        // A lambda instead of a constructor reference, so the provider class is not linked unless Visor is loaded.
        ProviderRegistry.registerVRProvider("visor", () -> new VisorVRPlayerDataProvider());

        EventNotifierFabric.registerEvents();

        InteractiveMC.onInit();
    }
}
