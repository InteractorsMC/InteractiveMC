/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.api.body;

import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivity.api.physics.body.Body;

// todo: rename to avatar
public interface PlayerAvatar<T extends Body & PlayerAvatarBody> {
    T getBodyPart(PlayerAvatarPart bodyPart);

    default boolean isPlayerBody(Body body) {
        return body instanceof PlayerAvatarBody part && getBodyPart(part.getAvatarPart()) == body;
    }

    /**
     * Applies tracking data to player body (this includes resizing).
     * @param vrPose Player pose in relative to torso
     */
    void applyTrackingData(VRPose vrPose);

    /**
     * Removes all physical bodies from world.
     */
    void remove();
}
