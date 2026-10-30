/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.util.platform;

import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.util.platform.services.IPlatformHelper;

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
