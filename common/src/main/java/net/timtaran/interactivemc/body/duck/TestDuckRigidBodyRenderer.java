/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.duck;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.clwn.interactivity.api.client.physics.render.BodyRenderer;
import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;

public class TestDuckRigidBodyRenderer implements BodyRenderer<TestDuckRigidBodyRenderer.TestDuckRenderState> {
    @Override
    public TestDuckRenderState createState() {
        return new TestDuckRenderState();
    }

    @Override
    public void extract(ExtractionContext context, Body body, TestDuckRenderState state) {
        state.packedLight = context.getPackedLight();
    }

    @Override
    public void submit(TestDuckRenderState state, RenderContext context) {
        BlockState blockState = Blocks.YELLOW_CONCRETE.defaultBlockState();

        float hx = TestDuckRigidBody.HALF_EXTENT;
        float hy = TestDuckRigidBody.HALF_EXTENT;
        float hz = TestDuckRigidBody.HALF_EXTENT;

        float fullWidth = hx * 2.0f;
        float fullHeight = hy * 2.0f;
        float fullDepth = hz * 2.0f;

        PoseStack poseStack = context.lowLevel().getPoseStack();
        poseStack.pushPose();

        poseStack.translate(-hx, -hy, -hz);
        poseStack.scale(fullWidth, fullHeight, fullDepth);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                blockState,
                poseStack,
                context.lowLevel().getBufferSource(),
                state.packedLight,
                OverlayTexture.NO_OVERLAY
        );

        poseStack.popPose();
    }

    public static class TestDuckRenderState {
        public int packedLight;
    }
}
