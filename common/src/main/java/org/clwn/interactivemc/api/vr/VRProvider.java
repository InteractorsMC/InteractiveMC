/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.vr;

import java.util.ServiceLoader;

/**
 * Do not import any non-loader or non-minecraft classes here as it will cause {@code ClassNotFoundException} if mod is not loaded,
 * do this in {@link VRDataProvider} instead
 */
public interface VRProvider {
    VRProvider CURRENT_VR_PROVIDER = Holder.INSTANCE;

    class Holder {
        private static final VRProvider INSTANCE = ServiceLoader
                .load(VRProvider.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .filter(VRProvider::isEnabled)
                .findFirst()
                .orElse(null);
    }

    VRDataProvider getDataProvider();

    boolean isEnabled();
}
