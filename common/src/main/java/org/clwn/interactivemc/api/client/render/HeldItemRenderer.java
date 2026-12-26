/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.clwn.interactivemc.api.vr.HeldItemPose;
import org.clwn.interactivemc.api.vr.VRProvider;

/**
 * Draws what a player holds, for avatar renderers.
 */
public final class HeldItemRenderer {
    private HeldItemRenderer() {
    }

    /**
     * @param poseStack at the tracked hand, see {@link HeldItemPose#apply}
     */
    public static void render(PoseStack poseStack, MultiBufferSource bufferSource, AbstractClientPlayer player, HumanoidArm arm, int packedLight) {
        InteractionHand hand = player.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        boolean leftHand = arm == HumanoidArm.LEFT;
        poseStack.pushPose();
        VRProvider.CURRENT_VR_PROVIDER.getDataProvider().getHeldItemPose()
                .apply(poseStack, player, hand, stack, minecraft.getTimer().getGameTimeDeltaPartialTick(true));
        minecraft.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(
                player, stack, leftHand ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                leftHand, poseStack, bufferSource, packedLight
        );
        poseStack.popPose();
    }
}
