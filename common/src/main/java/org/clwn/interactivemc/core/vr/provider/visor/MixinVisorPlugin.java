/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import org.clwn.interactivemc.core.util.MixinCompatPlugin;

public class MixinVisorPlugin extends MixinCompatPlugin {
    @Override
    public String getModId() {
        return "visor";
    }
}
