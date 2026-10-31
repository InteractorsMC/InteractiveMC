/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import org.clwn.interactivity.api.client.physics.render.BodyRenderer;
import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;

public class DefaultPlayerBodyRenderer implements BodyRenderer<DefaultPlayerBodyRenderer.RenderState> {
    @Override
    public RenderState createState() {
        return new RenderState();
    }

    @Override
    public void extract(ExtractionContext extractionContext, Body body, RenderState renderState) {

    }

    @Override
    public void submit(RenderState renderState, RenderContext renderContext) {

    }

    public record RenderState() {
    }


}
