/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.vr;

import com.github.stephengold.joltjni.readonly.RVec3Arg;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;

import java.util.Map;

@AllArgsConstructor
public class VRPoseImpl implements VRPose {
    Map<PlayerAvatarPart, VRBodyPartData> parts;

    @Getter
    private final boolean leftHanded;

    @Getter
    private final float playerScale;

    @Override
    public VRBodyPartData getBodyPartData(PlayerAvatarPart bodyPart) {
        return parts.get(bodyPart);
    }

    @Getter
    private final RVec3Arg origin;
}