/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.client;

import com.github.stephengold.joltjni.readonly.RVec3Arg;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.core.config.InteractiveMCConfig;
import org.jetbrains.annotations.Nullable;

public record FilteredVRPose(VRPose originalPose) implements VRPose {
    @Override
    public @Nullable VRBodyPartData getBodyPartData(PlayerAvatarPart bodyPart) {
        return InteractiveMCConfig.isTrackingEnabled(bodyPart) ? originalPose.getBodyPartData(bodyPart) : null;
    }

    @Override
    public boolean isLeftHanded() {
        return originalPose.isLeftHanded();
    }

    @Override
    public float getPlayerScale() {
        return originalPose.getPlayerScale();
    }

    @Override
    public RVec3Arg getOrigin() {
        return originalPose.getOrigin();
    }
}
