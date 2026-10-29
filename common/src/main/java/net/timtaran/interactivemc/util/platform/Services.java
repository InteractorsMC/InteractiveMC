/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.util.platform;

import net.timtaran.interactivemc.init.InteractiveMC;
import net.timtaran.interactivemc.util.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

/**
 * Provides platform specific implementations to the common code.
 * <p>
 * Implementations are located with {@link ServiceLoader}, every platform declares its own in
 * {@code META-INF/services} named with the fully qualified class name of the service.
 *
 * @author timtaran
 */
public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        InteractiveMC.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
