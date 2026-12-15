/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.body;

import com.github.stephengold.joltjni.RVec3;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.util.math.Conversions;

import java.util.UUID;

/**
 * Interface that all player avatar bodies must implement.
 */
public interface PlayerAvatarBody {
    UUID getPlayerId();
    PlayerAvatarPart getAvatarPart();

    /**
     * @return Body part's grab point in local space
     */
    Vec3Arg getGrabPoint();

    static <T extends Body & PlayerAvatarBody> RVec3 getWorldGrabPoint(T body) {
        return Op.plus(
                Conversions.toJolt(body.getPosition()),
                Op.star(Conversions.toJolt(body.getRotation()), body.getGrabPoint())
        );
    }
}
