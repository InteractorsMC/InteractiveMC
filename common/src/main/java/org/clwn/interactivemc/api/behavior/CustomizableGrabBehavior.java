/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.api.behavior;

import org.clwn.interactivemc.api.interaction.CustomGrabPointConfigurator;

/**
 * Allows to change default
 */
public record CustomizableGrabBehavior(
        CustomGrabPointConfigurator instantGrabConfigurator,
        CustomGrabPointConfigurator remoteGrabConfigurator
) {
}
