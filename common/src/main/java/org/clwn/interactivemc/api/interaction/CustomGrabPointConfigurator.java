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
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;

@FunctionalInterface
public interface CustomGrabPointConfigurator {
    /**
     * Defines where on the body a grabber attaches.
     *
     * @param player             the player interacting with the body
     * @param bodyPart           player body part interacting with the body
     * @param intersectionPoint  the intersection point between the grabber and the body,
     *                           relative to the body position (not center of mass).
     *                           Implementations may use this to determine the closest
     *                           valid grab point.
     *                           If the grab point is arbitrary, set {@link GrabPoint} position to
     *                           {@code intersectionPoint}.
     * @param rotationDifference the rotation difference between the grabber and the body.
     *                           If body shouldn't move, set {@link GrabPoint} rotation to
     *                           {@code rotationDifference}.
     * @return {@link GrabPoint}, or {@code null} to prevent grabbing.
     */
    GrabPoint configure(Player player, PlayerAvatarPart bodyPart, RVec3Arg intersectionPoint, QuatArg rotationDifference);
}
