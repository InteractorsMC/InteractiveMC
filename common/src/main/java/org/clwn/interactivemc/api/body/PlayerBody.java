/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.body;

import com.github.stephengold.joltjni.readonly.RVec3Arg;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivity.api.physics.body.Body;

public interface PlayerBody {
    Body getBodyPart(PlayerBodyPart bodyPart);

    /**
     * @return Body part's grab point in world space
     */
    RVec3Arg getBodyPartGrabPoint(PlayerBodyPart bodyPart);

    /**
     * Applies tracking data to player body
     * @param vrPose Player pose in relative to torso
     */
    void applyTrackingData(VRPose vrPose);

    void resize(float newScale);

    /**
     * Removes all physical bodies from world.
     */
    void remove();
}
