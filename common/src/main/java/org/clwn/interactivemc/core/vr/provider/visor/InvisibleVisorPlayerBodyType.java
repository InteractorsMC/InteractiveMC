/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.player.body.RegisterVRBodyType;
import org.vmstudio.visor.api.client.player.body.VRBodyType;
import org.vmstudio.visor.api.client.render.decoration.VRBodyRenderer;
import org.vmstudio.visor.api.common.addon.VisorAddon;

@RegisterVRBodyType
public class InvisibleVisorPlayerBodyType extends VRBodyType {
    public static final String ID = "invisible";

    private final InvisibleVisorPlayerBodyRenderer renderer = new InvisibleVisorPlayerBodyRenderer();

    public InvisibleVisorPlayerBodyType(@NotNull VisorAddon owner) {
        super(owner);
    }

    @Override
    public @NotNull String getId() {
        return ID;
    }

    @Override
    public boolean isSelectable() {
        return true;
    }

    @Override
    public ModelSelfVisibility getSelfModelVisibility() {
        return ModelSelfVisibility.NO_MODEL;
    }

    @Override
    public @NotNull VRBodyRenderer getRenderer() {
        return renderer;
    }
}

