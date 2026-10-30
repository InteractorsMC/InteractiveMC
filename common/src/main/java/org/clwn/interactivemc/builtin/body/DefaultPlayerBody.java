/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.builtin.body;

import com.github.stephengold.joltjni.readonly.RVec3Arg;
import org.clwn.interactivemc.api.body.PlayerBody;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRPose;

public class DefaultPlayerBody implements PlayerBody {
    public DefaultPlayerBody() {
        System.out.println("hello");
    }

    @Override
    public RVec3Arg getBodyPartGrabPoint(PlayerBodyPart bodyPart) {
        return null;
    }

    @Override
    public void applyTrackingData(VRPose vrPose) {

    }

    @Override
    public void resize(float newScale) {

    }

    public void close() {

    }
}
