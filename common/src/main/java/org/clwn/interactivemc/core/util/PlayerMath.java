/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.util;

import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.QuatArg;

// todo: give it an appropriate name
public class PlayerMath {
    public static Quat getForwardHeadRotation(QuatArg headRotation) {
        Vec3 forward = Op.star(headRotation, new Vec3(0f, 0f, -1f));
        Vec3 up = Op.star(headRotation, new Vec3(0f, 1f, 0f));

        float x = forward.getX() - forward.getY() * up.getX();
        float z = forward.getZ() - forward.getY() * up.getZ();
        // Only happens with the head nearly upside down
        if (x * x + z * z < 1e-6f) {
            x = forward.getX();
            z = forward.getZ();
        }

        // Rotating -Z by yaw around Y gives (-sin(yaw), 0, -cos(yaw))
        float yaw = (float) Math.atan2(-x, -z);
        return new Quat(0f, (float) Math.sin(yaw / 2f), 0f, (float) Math.cos(yaw / 2f));

    }
}
