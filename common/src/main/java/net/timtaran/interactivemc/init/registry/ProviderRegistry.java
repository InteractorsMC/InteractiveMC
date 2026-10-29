/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.init.registry;

import net.timtaran.interactivemc.bridge.vr.VRPlayerDataProvider;
import net.timtaran.interactivemc.bridge.vr.vivecraft.VivecraftVRPlayerDataProvider;
import net.timtaran.interactivemc.util.platform.Services;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ProviderRegistry {
    private ProviderRegistry() {}

    /**
     * VR providers by the id of the mod they require, in the order they are checked.
     */
    private static final Map<String, Supplier<VRPlayerDataProvider>> VR_PROVIDERS = new LinkedHashMap<>();

    private static VRPlayerDataProvider vrPlayerDataProvider;

    public static VRPlayerDataProvider getVrPlayerDataProvider() {
        return vrPlayerDataProvider;
    }

    /**
     * Registers a VR provider, which will be used if its mod is loaded.
     * <p>
     * Platform specific providers have to be registered before {@link #loadVRProviders()},
     * providers registered earlier take precedence.
     *
     * @param modId    the id of the VR mod
     * @param provider the provider factory, only called if the mod is loaded
     */
    public static void registerVRProvider(String modId, Supplier<VRPlayerDataProvider> provider) {
        VR_PROVIDERS.putIfAbsent(modId, provider);
    }

    public static void loadVRProviders() {
        registerVRProvider("vivecraft", VivecraftVRPlayerDataProvider::new);

        for (Map.Entry<String, Supplier<VRPlayerDataProvider>> entry : VR_PROVIDERS.entrySet()) {
            if (Services.PLATFORM.isModLoaded(entry.getKey())) {
                vrPlayerDataProvider = entry.getValue().get();
                return;
            }
        }

        throw new IllegalStateException("No supported VR provider found");
    }
}
