/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.renderer;

import com.github.stephengold.joltjni.readonly.Vec3Arg;
import com.mojang.blaze3d.vertex.PoseStack;
import net.timtaran.interactivemc.body.player.physics.AbstractPlayerBodyPartRigidBody;
import net.timtaran.interactivemc.util.client.render.WireframeRenderer;
import org.clwn.interactivity.api.client.physics.render.BodyRenderer;
import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;

public class PlayerBodyPartRenderer implements BodyRenderer<PlayerBodyPartRenderer.PlayerBodyPartRenderState> {
    @Override
    public PlayerBodyPartRenderState createState() {
        return new PlayerBodyPartRenderState();
    }

    @Override
    public void extract(ExtractionContext context, Body body, PlayerBodyPartRenderState state) {
        state.halfExtents = ((AbstractPlayerBodyPartRigidBody) body).getHalfExtents();
        state.packedLight = context.getPackedLight();
    }

    @Override
    public void submit(PlayerBodyPartRenderState state, RenderContext context) {
        renderWireframe(state, context, 1.0f, 1.0f, 0.0f, 1.0f);
    }

    static void renderWireframe(PlayerBodyPartRenderState state, RenderContext context, float r, float g, float b, float a) {
        float hx = state.halfExtents.getX();
        float hy = state.halfExtents.getY();
        float hz = state.halfExtents.getZ();

        float fullWidth = hx * 2.0f;
        float fullHeight = hy * 2.0f;
        float fullDepth = hz * 2.0f;

        PoseStack poseStack = context.lowLevel().getPoseStack();
        poseStack.pushPose();

        poseStack.translate(-hx, -hy, -hz);
        poseStack.scale(fullWidth, fullHeight, fullDepth);

        WireframeRenderer.renderUnitCubeWireframe(poseStack, context.lowLevel().getBufferSource(), state.packedLight, r, g, b, a);

        poseStack.popPose();
    }

    public static class PlayerBodyPartRenderState {
        public Vec3Arg halfExtents;
        public int packedLight;
    }
}
