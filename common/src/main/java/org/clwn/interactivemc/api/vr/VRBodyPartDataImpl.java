/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.vr;

import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * All params ownership should be passed to this object, or they should not be modified from creation moment.
 */
@Getter
@AllArgsConstructor
public class VRBodyPartDataImpl implements VRBodyPartData {
    RVec3Arg position;
    QuatArg rotation;
    Vec3Arg direction;
}
