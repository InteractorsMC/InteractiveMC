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
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.neoforge.event.EventNotifierNeoforge;

@Mod(InteractiveMC.MOD_ID)
public final class InteractiveMCNeoForge {
    /**
     * Constructor called during NeoForge mod initialization.
     */
    public InteractiveMCNeoForge() {
        NeoForge.EVENT_BUS.register(EventNotifierNeoforge.class);

        InteractiveMC.init();
    }
}
