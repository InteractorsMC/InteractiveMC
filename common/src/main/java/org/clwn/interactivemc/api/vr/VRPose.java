/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.vr;

import com.github.stephengold.joltjni.readonly.RVec3Arg;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.jetbrains.annotations.Nullable;

public interface VRPose {
    // todo: body part could store float args relative to origin
    @Nullable VRBodyPartData getBodyPartData(PlayerAvatarPart bodyPart);
    boolean isLeftHanded();
    float getPlayerScale();

    RVec3Arg getOrigin();
}
