/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.init;

import com.mojang.logging.LogUtils;
import eu.midnightdust.lib.config.MidnightConfig;
import net.timtaran.interactivemc.init.registry.*;
import net.timtaran.interactivemc.network.PacketRegistry;
import org.slf4j.Logger;

/**
 * The main class for the InteractiveMC mod.
 *
 * @author timtaran
 */
public class InteractiveMC {
    public static final String MOD_ID = "interactivemc";
    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Called during the common initialization phase (Server and Client).
     * Initializes registries and packets.
     * <p>
     * Must be called after Interactivity is initialized.
     */
    public static void onInit() {
        LOGGER.info("Initializing InteractiveMC");

        MidnightConfig.init(MOD_ID, InteractiveMCConfig.class);

        ProviderRegistry.loadVRProviders();

        EventRegistry.register();
        BodyRegistry.register();
        PacketRegistry.registerPackets();
    }

    /**
     * Called during the client-side initialization phase.
     * Initializes client-specific components.
     */
    public static void onClientInit() {
        LOGGER.info("Initializing InteractiveMC Client");

        EventRegistry.registerClient();
        BodyRegistry.registerClient();
    }
}
