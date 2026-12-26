/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.clwn.interactivemc.api.vr.HeldItemPose;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.common.HandType;


public final class VisorHeldItemPose implements HeldItemPose {
    public static final VisorHeldItemPose INSTANCE = new VisorHeldItemPose();

    private static final float ENTITY_SCALE = 0.9375f;
    private static final float GRIP_Y = 0.65f;

    private VisorHeldItemPose() {
    }

    @Override
    public void apply(PoseStack poseStack, AbstractClientPlayer player, InteractionHand hand, ItemStack stack, float partialTick) {
        poseStack.scale(ENTITY_SCALE, ENTITY_SCALE, ENTITY_SCALE);

        poseStack.mulPose(Axis.XP.rotationDegrees(-90f));
        poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        float armsScale = VRClientSettings.getPlayerModelArmsScale();
        poseStack.scale(armsScale, 1f, armsScale);
        poseStack.translate(0f, GRIP_Y, 0f);
        poseStack.scale(1f, armsScale, 1f);
        poseStack.translate(0f, -GRIP_Y, 0f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90f));
        poseStack.mulPose(Axis.YP.rotationDegrees(180f));
        poseStack.translate(0f, 0.125f, 0.625f);

        HandType handType = HandType.fromMc(hand);
        // The natural order of the poses is the highest priority first
        VisorAPI.addonManager().getRegistries().itemPoses().getAllComponents().stream()
                .filter(pose -> pose.isEnabledAndCanApplyPose(player, handType, stack))
                .sorted()
                .findFirst()
                .ifPresent(pose -> pose.applyPose(poseStack, player, handType, stack, 0f, partialTick));
    }
}
