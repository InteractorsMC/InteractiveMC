/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

public class InvisiblePlayerRenderer extends PlayerRenderer {
    public InvisiblePlayerRenderer(EntityRendererProvider.Context ctx, boolean slim) { super(ctx, slim); }

    @Override
    public void render(AbstractClientPlayer player, float yaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int light) {
        // draw nothing
    }

    @Override public void renderRightHand(PoseStack ps, MultiBufferSource b, int l, AbstractClientPlayer p) {}
    @Override public void renderLeftHand(PoseStack ps, MultiBufferSource b, int l, AbstractClientPlayer p) {}
}
