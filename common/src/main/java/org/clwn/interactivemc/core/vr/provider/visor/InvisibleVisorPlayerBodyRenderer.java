/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.player.VRClientPlayer;
import org.vmstudio.visor.api.client.render.decoration.VRBodyRenderer;
import org.vmstudio.visor.api.client.render.decoration.VRDecorator;

import java.util.*;

// todo: handle items in hand
public class InvisibleVisorPlayerBodyRenderer implements VRBodyRenderer {
    private final List<PlayerRenderer> renderers = new ArrayList<>();

    @Override public void renderDecoration(@NotNull VRDecorator d, @NotNull PoseStack ps, float pt) {}

    @Override
    public void initModels(EntityRendererProvider.Context context) {
        renderers.add(new InvisiblePlayerRenderer(context, true));
    }

    @Override
    public void clearModels() {
        VRBodyRenderer.super.clearModels();
    }

    @Override
    public @NotNull PlayerRenderer getModelRenderer(@NotNull VRClientPlayer p, @NotNull String name) {
        return renderers.getFirst();
    }

    @Override public @NotNull Collection<PlayerRenderer> getModelRenderers() { return renderers; }
}
