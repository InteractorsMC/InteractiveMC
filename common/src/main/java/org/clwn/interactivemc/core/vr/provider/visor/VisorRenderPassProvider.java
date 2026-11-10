/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import org.clwn.interactivity.api.client.util.render.RenderPassProvider;
import org.vmstudio.visor.api.VisorAPI;

public class VisorRenderPassProvider implements RenderPassProvider {
    @Override
    public boolean isActive() {
        return VisorAPI.clientState().stateMode().isActive();
    }

    @Override
    public boolean isFirstPerson() {
        return VisorAPI.clientState().renderPass().isFirstPerson();
    }

    @Override
    public boolean isThirdPerson() {
        return VisorAPI.clientState().renderPass().isThirdPerson();
    }
}
