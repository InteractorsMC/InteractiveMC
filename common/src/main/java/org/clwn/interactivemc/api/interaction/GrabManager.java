/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.api.interaction;

import com.github.stephengold.joltjni.SixDofConstraint;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.jetbrains.annotations.Nullable;


public interface GrabManager {
    /**
     * @return the body held by the body part
     */
    @Nullable Body getGrabbedBody(Player player, PlayerAvatarPart bodyPart);

    @Nullable Constraint<SixDofConstraint> getGrabConstraint(Player player, PlayerAvatarPart bodyPart);

    void attemptGrab(ServerPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart);

    void attemptRelease(ServerPhysicsWorld physicsWorld, Player player, PlayerAvatarPart bodyPart);
}
