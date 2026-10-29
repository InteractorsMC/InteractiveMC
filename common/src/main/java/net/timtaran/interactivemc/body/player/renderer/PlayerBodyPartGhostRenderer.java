/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.renderer;

import org.clwn.interactivity.api.client.render.RenderContext;

public class PlayerBodyPartGhostRenderer extends PlayerBodyPartRenderer {
    @Override
    public void submit(PlayerBodyPartRenderState state, RenderContext context) {
        renderWireframe(state, context, 1.0f, 1.0f, 1.0f, 0.5f);
    }
}
