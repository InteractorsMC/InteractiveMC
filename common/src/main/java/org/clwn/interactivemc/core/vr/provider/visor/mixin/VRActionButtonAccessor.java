/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.vmstudio.visor.api.client.input.action.framework.VRActionButton;

@Mixin(value = VRActionButton.class, remap = false)
public interface VRActionButtonAccessor {
    @Invoker("onPress")
    void invokeOnPress();

    @Invoker("onRelease")
    void invokeOnRelease();
}
