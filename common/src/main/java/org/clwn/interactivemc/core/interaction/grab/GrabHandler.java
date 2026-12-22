/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.interaction.grab;

import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EAxis;
import com.github.stephengold.joltjni.enumerate.EConstraintSpace;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.ConstBody;
import com.github.stephengold.joltjni.readonly.ConstBodyLockInterface;
import com.github.stephengold.joltjni.readonly.ConstNarrowPhaseQuery;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarBody;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.event.GrabEvent;
import org.clwn.interactivemc.api.interaction.GrabPoint;
import org.clwn.interactivemc.core.interaction.PlayerInteractionState;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.physics.constraint.ConstraintType;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.physics.world.SimulatedPhysicsWorld;
import org.clwn.interactivity.api.util.math.Conversions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class GrabHandler {
    private static final float GRAB_RADIUS = 0.15f;
    private static final Vec3 GRAB_SHAPE_SCALE = new Vec3(1f, 1f, 1f);

    /**
     * Ray distance to detect possible grabbed bodies.
     */
    private static final float REMOTE_GRAB_DISTANCE = 7.5f;

    /**
     * Distance from grabbed body where grabber can pull it.
     */
    private static final float REMOTE_GRAB_MAX_DISTANCE = 10f;

    public record GrabResult(@NotNull Body grabbedBody, @Nullable Constraint<SixDofConstraint> grabConstraint, boolean isAttached) {
    }

    public static @Nullable GrabResult attemptGrab(ServerPhysicsWorld physicsWorld, Player player, PlayerInteractionState playerState, PlayerAvatarPart bodyPart) {
        ConstBodyLockInterface lockInterface = physicsWorld.getJoltBridge().getBodyLockInterface();

        GrabResult instantGrabResult = attemptInstantGrab(physicsWorld, lockInterface, player, playerState, bodyPart);
        if (instantGrabResult != null) {
            return instantGrabResult;
        }

        return attemptRemoteGrab(physicsWorld, lockInterface, player, playerState, bodyPart);
    }

    @Nullable
    private static GrabResult attemptInstantGrab(ServerPhysicsWorld physicsWorld, ConstBodyLockInterface lockInterface, Player player, PlayerInteractionState playerState, PlayerAvatarPart bodyPart) {
        List<Candidate> candidates = findInstantGrabCandidates(physicsWorld, lockInterface, player.getUUID(), playerState.getPlayerAvatar().getBodyPart(bodyPart));

        for (Candidate candidate : candidates) {
            GrabResult grabResult = tryGrabCandidate(physicsWorld, lockInterface, player, playerState, bodyPart, candidate, true);
            if (grabResult != null) return grabResult;
        }

        return null;
    }

    /**
     * @return List of candidates sorted by closest
     */
    public static <T extends Body & PlayerAvatarBody> @NotNull List<Candidate> findInstantGrabCandidates(PhysicsWorld physicsWorld, ConstBodyLockInterface lockInterface, UUID playerId, T avatarBody) {
        ConstNarrowPhaseQuery narrowPhaseQuery = physicsWorld.getJoltBridge().getNarrowPhaseQuery();

        List<Candidate> candidates = new ArrayList<>();

        try (
                CollideShapeSettings settings = new CollideShapeSettings();
                SphereShape shape = new SphereShape(GRAB_RADIUS);
                AllHitCollideShapeCollector collector = new AllHitCollideShapeCollector()
        ) {

            RVec3Arg grabPoint = PlayerAvatarBody.getWorldGrabPoint(avatarBody);

            RMat44 comTransform = RMat44.sRotationTranslation(
                    Conversions.toJolt(avatarBody.getRotation()),
                    grabPoint
            );

            narrowPhaseQuery.collideShape(
                    shape,
                    GRAB_SHAPE_SCALE,
                    comTransform,
                    settings,
                    grabPoint,
                    collector
            );

            List<CollideShapeResult> results = collector.getHits().stream()
                    .sorted(Comparator.comparingDouble(
                            (CollideShapeResult result) ->
                                    result.getContactPointOn2().lengthSq()
                    ))
                    .toList();

            for (CollideShapeResult result : results) {
                Body candidate = physicsWorld.getBodyManager().getBodyByJoltId(result.getBodyId2());
                if (candidate == null
                        || candidate instanceof PlayerAvatarBody avatarCandidate
                        && playerId.equals(avatarCandidate.getPlayerId())
                ) {
                    continue;
                }

                try (BodyLockRead lock = new BodyLockRead(lockInterface, candidate.getPhysicsId())) {
                    if (!lock.succeededAndIsInBroadPhase()) {
                        continue;
                    }

                    ConstBody body = lock.getBody();

                    RVec3 contactPointLocal = Op.plus(grabPoint, result.getContactPointOn2());
                    contactPointLocal.transformInPlace(body.getInverseCenterOfMassTransform());

                    candidates.add(new Candidate(candidate, contactPointLocal));
                }
            }
        }

        return candidates;
    }

    public record Candidate(Body body, RVec3Arg grabOnBody) {
    }

    private static @Nullable GrabPoint candidateToGrabPoint(PhysicsWorld physicsWorld, Player player, Candidate candidate, PlayerInteractionState playerState, PlayerAvatarPart bodyPart, boolean isRemote) {
        GrabPoint grabPoint = new GrabPoint(
                candidate.grabOnBody(),
                Op.star(
                        Conversions.toJolt(playerState.getPlayerAvatar().getBodyPart(bodyPart).getRotation()).conjugated(),
                        Conversions.toJolt(candidate.body().getRotation())
                ),
                true
        );

        GrabEvent grabEvent = new GrabEvent(physicsWorld, candidate.body(), player, bodyPart, isRemote, grabPoint);
        InteractivityAPI.getInstance().getEventBus().publishEvent(grabEvent);

        return grabEvent.isCanceled() ? null : grabEvent.getGrabPoint();
    }

    private static @Nullable GrabResult tryGrabCandidate(ServerPhysicsWorld physicsWorld, ConstBodyLockInterface lockInterface, Player player, PlayerInteractionState playerState, PlayerAvatarPart bodyPart, Candidate candidate, boolean isRemote) {
        // todo: terrain grab

        GrabPoint grabPoint = candidateToGrabPoint(physicsWorld, player, candidate, playerState, bodyPart, isRemote);

        if (grabPoint == null) {
            return null;
        }

        Constraint<SixDofConstraint> constraint = attach(physicsWorld, lockInterface, playerState, bodyPart, candidate.body(), grabPoint);
        if (constraint == null) {
            return null;
        }

        if (!isRemote) {
            constraint.modify((sixDofConstraint) -> sixDofConstraint.setEnabled(false));
        }

        physicsWorld.getContactManager().ignoreCollision(playerState.getPlayerAvatar().getBodyPart(bodyPart), candidate.body());

        return new GrabResult(candidate.body(), constraint, isRemote);
    }

    public static @Nullable Constraint<SixDofConstraint> attach(ServerPhysicsWorld physicsWorld, ConstBodyLockInterface lockInterface, PlayerInteractionState playerState, PlayerAvatarPart bodyPart, Body grabbedBody, GrabPoint grabPoint) {
        RVec3 grabPointGrabberCOM;

        var playerBody = playerState.getPlayerAvatar().getBodyPart(bodyPart);
        RVec3Arg bodyPartGrabPoint = PlayerAvatarBody.getWorldGrabPoint(playerBody);

        try (BodyLockRead lock = new BodyLockRead(lockInterface, playerBody.getPhysicsId())) {
            if (!lock.succeededAndIsInBroadPhase()) {
                return null;
            }

            grabPointGrabberCOM = lock.getBody().getInverseCenterOfMassTransform().multiply3x4(
                    bodyPartGrabPoint
            );
        }

        Constraint<SixDofConstraint> constraint = physicsWorld.getConstraintManager().createConstraint(
                playerBody,
                grabbedBody,
                ConstraintType.SIX_DOF,
                settings -> {
                    settings.setSpace(EConstraintSpace.LocalToBodyCom);

                    settings.setPosition1(grabPointGrabberCOM);

                    settings.setPosition2(grabPoint.position());

                    settings.makeFixedAxis(EAxis.TranslationX);
                    settings.makeFixedAxis(EAxis.TranslationY);
                    settings.makeFixedAxis(EAxis.TranslationZ);

                    settings.setAxisX1(grabPoint.rotation().rotateAxisX());
                    settings.setAxisY1(grabPoint.rotation().rotateAxisY());
                    settings.setAxisX2(new Vec3(1, 0, 0));
                    settings.setAxisY2(new Vec3(0, 1, 0));

                    if (grabPoint.lockRotation()) {
                        settings.makeFixedAxis(EAxis.RotationX);
                        settings.makeFixedAxis(EAxis.RotationY);
                        settings.makeFixedAxis(EAxis.RotationZ);
                    }
                }
        );

        return constraint;
    }

    private static @Nullable GrabResult attemptRemoteGrab(ServerPhysicsWorld physicsWorld, ConstBodyLockInterface lockInterface, Player player, PlayerInteractionState playerState, PlayerAvatarPart bodyPart) {
        List<Candidate> candidates = findRemoteGrabCandidates(physicsWorld, lockInterface, player.getUUID(), playerState.getPlayerAvatar().getBodyPart(bodyPart));

        for (Candidate candidate : candidates) {
            return tryGrabCandidate(physicsWorld, lockInterface, player, playerState, bodyPart, candidate, false);
        }

        return null;
    }

    public static <T extends Body & PlayerAvatarBody> @NotNull List<Candidate> findRemoteGrabCandidates(PhysicsWorld physicsWorld, ConstBodyLockInterface lockInterface, UUID playerId, T avatarBody) {
        ConstNarrowPhaseQuery narrowPhaseQuery = physicsWorld.getJoltBridge().getNarrowPhaseQuery();

        List<Candidate> candidates = new ArrayList<>();

        RVec3Arg grabPoint = PlayerAvatarBody.getWorldGrabPoint(avatarBody);
        Vec3 directionAndDist = Op.star(
                Conversions.toJolt(avatarBody.getRotation()).rotateAxisZ(),
                REMOTE_GRAB_DISTANCE
        );

        try (
                RRayCast ray = new RRayCast(grabPoint, directionAndDist);
                RayCastSettings settings = new RayCastSettings();
                AllHitCastRayCollector collector = new AllHitCastRayCollector()
        ) {

            narrowPhaseQuery.castRay(
                    ray,
                    settings,
                    collector
            );

            List<RayCastResult> results = collector.getHits().stream()
                    .sorted(Comparator.comparingDouble(
                            BroadPhaseCastResult::getFraction
                    ))
                    .toList();

            for (RayCastResult result : results) {
                Body candidate = physicsWorld.getBodyManager().getBodyByJoltId(result.getBodyId());
                if (candidate == null
                        || candidate instanceof PlayerAvatarBody avatarCandidate
                        && playerId.equals(avatarCandidate.getPlayerId())
                ) {
                    continue;
                }

                try (BodyLockRead lock = new BodyLockRead(lockInterface, candidate.getPhysicsId())) {
                    if (!lock.succeededAndIsInBroadPhase()) {
                        continue;
                    }

                    ConstBody body = lock.getBody();

                    RVec3 hitPosLocal = ray.getPointOnRay(result.getFraction());
                    hitPosLocal.transformInPlace(body.getInverseCenterOfMassTransform());

                    candidates.add(new Candidate(candidate, hitPosLocal));
                }
            }
        }

        return candidates;
    }

    public static boolean attachIfWithinReach(SimulatedPhysicsWorld physicsWorld, Player player, PlayerInteractionState playerState, PlayerAvatarPart bodyPart) {
        ConstBodyLockInterface lockInterface = physicsWorld.getJoltBridge().getBodyLockInterface();

        PlayerInteractionState.AvatarPartData partData = playerState.getBodyPartData().get(bodyPart);

        List<Candidate> candidates = findRemoteGrabCandidates(physicsWorld, lockInterface, player.getUUID(), playerState.getPlayerAvatar().getBodyPart(bodyPart));

        if (candidates.stream().anyMatch(candidate -> candidate.body == partData.getGrabbedBody())) {
            partData.getConstraint().modify((sixDofConstraint) -> sixDofConstraint.setEnabled(true));
            return true;
        }

        return false;
    }

    public static void attemptRelease(ServerPhysicsWorld physicsWorld, PlayerInteractionState playerState, PlayerAvatarPart bodyPart) {
        physicsWorld.getConstraintManager().removeConstraint(playerState.getBodyPartData().get(bodyPart).getConstraint());
        physicsWorld.getContactManager().unignoreCollision(playerState.getPlayerAvatar().getBodyPart(bodyPart), playerState.getBodyPartData().get(bodyPart).getGrabbedBody());
    }
}
