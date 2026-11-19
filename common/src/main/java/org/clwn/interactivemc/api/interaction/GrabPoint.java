/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.api.interaction;

import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;

/**
 * Grab point for grab interaction with body.
 *
 * @param position     position of grab relative to target body center of mass
 * @param rotation     difference in rotation between grabber body and grab point after grab
 * @param lockRotation locks grabbed body rotation
 */
public record GrabPoint(RVec3Arg position, QuatArg rotation, boolean lockRotation) {
}
