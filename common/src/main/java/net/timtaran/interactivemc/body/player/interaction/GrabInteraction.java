/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package net.timtaran.interactivemc.body.player.interaction;


import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EConstraintSpace;
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.ConstBody;
import com.github.stephengold.joltjni.readonly.ConstBodyLockInterface;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import net.minecraft.world.entity.player.Player;
import net.timtaran.interactivemc.body.player.PlayerBodyManager;
import net.timtaran.interactivemc.body.player.PlayerBodyPart;
import net.timtaran.interactivemc.body.player.data.PlayerBodyPartData;
import net.timtaran.interactivemc.body.player.store.ClientPlayerBodyDataStore;
import net.timtaran.interactivemc.body.player.store.PlayerBodyDataStore;
import net.timtaran.interactivemc.body.type.GrabPoint;
import net.timtaran.interactivemc.body.type.IGrabbable;
import net.timtaran.interactivemc.init.InteractiveMC;
import net.timtaran.interactivemc.init.registry.ProviderRegistry;
import net.timtaran.interactivemc.mixin.bridge.vr.vivecraft.KeyMappingHandlingMixin;
import net.timtaran.interactivemc.util.PlayerBodyPartTransforms;
import net.timtaran.interactivemc.util.interactivity.InteractivityClientUtils;
import net.timtaran.interactivemc.util.interactivity.JoltBodyIndex;
import net.timtaran.interactivemc.util.vr.VRPoseHistory;
import net.timtaran.interactivemc.util.vr.data.VRBodyPartData;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.constraint.Constraint;
import org.clwn.interactivity.api.physics.constraint.ConstraintManager;
import org.clwn.interactivity.api.physics.constraint.ConstraintType;
import org.clwn.interactivity.api.physics.world.JoltBridge;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.util.math.Conversions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Handles the logic for physical interactions between a player and objects in the world.
 * <p>
 * This class manages the detection of grabbable objects using sphere-casting,
 * the creation of physical constraints (joints) to "attach" objects to the player's
 * hands, and the subsequent release of those objects.
 * <p>
 * This class is only intended for use by {@link PlayerBodyManager}.
 *
 * @author timtaran
 * @see PlayerBodyManager
 */
public class GrabInteraction {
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

    /**
     * How many ticks back the previous pose will be taken when calculating velocity changes for pulling body.
     */
    private static final int PULL_PREVIOUS_POSE_TICKS = 3;
    private static final double PULL_THRESHOLD = 0.1;

    private static final float PULL_MAGNITUDE_STIFFNESS = 45f;
    private static final float PULL_MAGNITUDE_DAMPING = 12f;
    private static final float PULL_MIN_FORCE = 5f;
    private static final float PULL_MAX_FORCE = 3500f;

    private final ServerPhysicsWorld world;
    private final PlayerBodyManager playerBodyManager;

    public GrabInteraction(ServerPhysicsWorld world, PlayerBodyManager playerBodyManager) {
        this.world = world;
        this.playerBodyManager = playerBodyManager;
    }

    /**
     * Result of a grab attempt.
     *
     * @param grabbedBody    the body that was grabbed
     * @param grabConstraint the grab constraint that was created
     * @see PlayerBodyPartData
     */
    public record GrabResult(@NotNull Body grabbedBody, @Nullable Constraint<FixedConstraint> grabConstraint) {
    }

    /**
     * Result of a shape intersection.
     *
     * @param bodyId            the Jolt body ID of the intersected body
     * @param bodyContactPoint  the contact point on the intersected body in world space
     */
    private record ShapeIntersection(int bodyId, Vec3 bodyContactPoint) {
    }

    /**
     * Attempts to grab an object using the specified player's body part.
     *
     * @param player          the player attempting to grab
     * @param grabberBody     the body that is grabbing
     * @param playerBodyPart  the player's body part
     * @param isRemoteAllowed whether remote grabbing (raycast-based) is allowed if no bodies are within grab radius
     * @return the body that was grabbed, or null if no body was grabbed
     */
    @Nullable
    public GrabResult grab(Player player, Body grabberBody, PlayerBodyPart playerBodyPart, boolean isRemoteAllowed) {
        ConstBodyLockInterface lockInterface = world.getJoltBridge().getBodyLockInterface();

        RVec3 worldGrabPoint;
        Quat grabberRotation;

        try (BodyLockRead lock = new BodyLockRead(lockInterface, getJoltBodyId(grabberBody))) {
            ConstBody body = lock.getBody();
            if (body == null)
                return null;

            worldGrabPoint = getBodyPartGrabPointWorld(body, playerBodyPart, PlayerBodyDataStore.playerData.get(player.getUUID()).getPlayerScale());
            grabberRotation = body.getRotation();
        }

        System.out.println("worldGrabPoint_grab: " + worldGrabPoint);

        // Performing instant grab checks (body will be teleported and attached)
        GrabResult instantGrabResult = tryInstantGrab(lockInterface, player, grabberBody, worldGrabPoint, grabberRotation, playerBodyPart);
        if (!isRemoteAllowed || instantGrabResult != null) {
            return instantGrabResult;
        }

        // No bodies available for grabbing at the point, performing raycast to find one to pull
        return tryRemoteGrab(lockInterface, player, grabberBody, worldGrabPoint, playerBodyPart);
    }

    /**
     * Attempts to instant grab an object using the specified player's hand.
     * <p>
     * This method performs a sphere cast from the grab point and tries to grab the closest
     * non-player body within the grab radius.
     */
    @Nullable
    private GrabResult tryInstantGrab(ConstBodyLockInterface lockInterface, Player player, Body grabberBody, RVec3 worldGrabPoint, QuatArg grabberRotation, PlayerBodyPart playerBodyPart) {
        List<ShapeIntersection> intersections = findInstantGrabCandidates(player, worldGrabPoint, grabberRotation);

        intersections.sort(Comparator.comparingDouble(result -> { // sort by closest intersection point to grab point.
            Vec3 p = result.bodyContactPoint();

            double dx = p.getX() - worldGrabPoint.x();
            double dy = p.getY() - worldGrabPoint.y();
            double dz = p.getZ() - worldGrabPoint.z();

            return dx * dx + dy * dy + dz * dz;
        }));

        int size = intersections.size();
        int[] bodyIds = new int[size + 1];

        for (int i = 0; i < size; i++) {
            bodyIds[i] = intersections.get(i).bodyId();
        }

        bodyIds[size] = getJoltBodyId(grabberBody);

        try (BodyLockMultiWrite lock = new BodyLockMultiWrite(lockInterface, bodyIds)) {
            com.github.stephengold.joltjni.Body grabberJoltBody = lock.getBody(size);

            for (int i = 0; i < size; i++) {
                com.github.stephengold.joltjni.Body grabbedJoltBody = lock.getBody(i);

                if (!grabbedJoltBody.isInBroadPhase())
                    continue;

                ShapeIntersection intersection = intersections.get(i);

                System.out.println(intersection);

                GrabResult grabResult = tryInstantGrabCandidate(player, grabberBody, grabberJoltBody, grabbedJoltBody, playerBodyPart, intersection, worldGrabPoint);

                if (grabResult != null) return grabResult;
            }
        }

        return null;
    }

    @NotNull
    private List<ShapeIntersection> findInstantGrabCandidates(Player player, RVec3 worldGrabPoint, QuatArg grabberRotation) {
        try (ObjectLayerFilter olFilter = new ObjectLayerFilter() {
            @Override
            public boolean shouldCollide(int objectLayer) {
                return objectLayer != ObjectLayer.NON_MOVING.getValue();
            }
        };
             BroadPhaseLayerFilter bplFilter = new BroadPhaseLayerFilter();
             BodyFilter bodyFilter = new BodyFilter(); // runtime checks works really strange so we will check body ids below
             SphereShape shape = new SphereShape(GRAB_RADIUS);
             CollideShapeSettings settings = new CollideShapeSettings();
             AllHitCollideShapeCollector collector = new AllHitCollideShapeCollector()) {

            RVec3Arg base = new RVec3(0.0f, 0.0f, 0.0f);
            RMat44 comTransform = RMat44.sRotationTranslation(grabberRotation, worldGrabPoint);

            world.getJoltBridge().getNarrowPhaseQuery().collideShape(shape, GRAB_SHAPE_SCALE, comTransform, settings, base, collector, bplFilter, olFilter, bodyFilter);

            List<ShapeIntersection> intersections = new ArrayList<>();
            for (CollideShapeResult hit : collector.getHits()) {
                int bodyId = hit.getBodyId2();

                if (PlayerBodyDataStore.isPlayerControlledBody(player.getUUID(), JoltBodyIndex.get(world, bodyId)))
                    continue;

                intersections.add(new ShapeIntersection(bodyId, hit.getContactPointOn2()));
            }

            return intersections;
        }
    }

    @Nullable
    private GrabResult tryInstantGrabCandidate(Player player, Body grabberBody, com.github.stephengold.joltjni.Body grabberJoltBody, com.github.stephengold.joltjni.Body grabbedJoltBody, PlayerBodyPart playerBodyPart, ShapeIntersection intersection, RVec3Arg worldGrabPoint) {
        if (grabbedJoltBody.getObjectLayer() != ObjectLayer.TERRAIN.getValue()) { // Interactivity doesn't have Body for terrain, so we separate terrain and other bodies logic here
            Body grabbedBody = JoltBodyIndex.get(world, intersection.bodyId());

            if (grabbedBody == null) {
                InteractiveMC.LOGGER.warn("grabbedBody is null for body ID: {}", intersection.bodyId());
                return null;
            }

            // calculating intersection point and body center offset
            RVec3 bodyContactPointOffset = Op.minus(intersection.bodyContactPoint().toRVec3(), grabbedJoltBody.getPosition()); // todo: move before physics layer check when terrain grabbing is implemented

            @Nullable GrabPoint grabPoint = null;
            boolean isGrabbable = grabbedBody instanceof IGrabbable;

            if (isGrabbable) {
                RVec3 bodyContactPointLocal = new RVec3(bodyContactPointOffset);
                bodyContactPointLocal.rotateInPlace(grabbedJoltBody.getRotation().conjugated());

                QuatArg rotationDifference = Op.star(grabberJoltBody.getRotation().conjugated(), grabbedJoltBody.getRotation());

                grabPoint = ((IGrabbable) grabbedBody).getGrabPoint(player, playerBodyPart, bodyContactPointLocal, rotationDifference);

                if (grabPoint == null)
                    return null;

                bodyContactPointOffset = new RVec3(grabPoint.position());
                bodyContactPointOffset.rotateInPlace(grabbedJoltBody.getRotation());
            }

            Constraint<FixedConstraint> constraint;

            // Calculate a new world-space position for the body so that the local contact point
            // aligns exactly with the desired grab point in world space.
            if (grabbedJoltBody.isDynamic() && !PlayerBodyDataStore.isBodyGrabbed(grabberJoltBody.getId())) {
                // move body to grabber
                grabbedJoltBody.setPositionAndRotationInternal(
                        Op.minus(worldGrabPoint, bodyContactPointOffset),
                        isGrabbable ? Op.star(grabberJoltBody.getRotation(), grabPoint.rotation()) : grabbedJoltBody.getRotation()
                );
                constraint = attach(grabberBody, grabbedBody, worldGrabPoint, player, playerBodyPart);
                System.out.println("Attaching " + grabbedBody.getClass().getSimpleName() + " to " + grabberBody.getClass().getSimpleName() + " at " + worldGrabPoint);
            } else {
                // move grabber to body
                RVec3 bodyContactPoint = Op.plus(grabbedJoltBody.getPosition(), bodyContactPointOffset);

                grabberJoltBody.setPositionAndRotationInternal(
                        Op.minus(
                                bodyContactPoint,
                                PlayerBodyPartTransforms.getGrabPointRotatedLocal(grabberJoltBody.getRotation(), playerBodyPart, PlayerBodyDataStore.playerData.get(player.getUUID()).getPlayerScale())
                        ),
                        isGrabbable ? Op.star(grabbedJoltBody.getRotation(), grabPoint.rotation().conjugated()) : grabberJoltBody.getRotation()
                );
                constraint = attach(grabberBody, grabbedBody, bodyContactPoint, player, playerBodyPart);
                System.out.println("Attaching " + grabberBody.getClass().getSimpleName() + " to " + grabbedBody.getClass().getSimpleName() + " at " + bodyContactPoint);
            }

            // todo: ignore collisions between grabber and grabbed bodies once Interactivity supports body pairs ignoring

            return new GrabResult(grabbedBody, constraint);

        } // todo add terrain grab after implementing client-side prediction

        return null;
    }

    @Nullable
    private GrabResult tryRemoteGrab(ConstBodyLockInterface lockInterface, Player player, Body grabberBody, RVec3 worldGrabPoint, PlayerBodyPart playerBodyPart) {  // todo replace with RVec3Arg
        VRBodyPartData bodyPartData = PlayerBodyDataStore.playerData.get(player.getUUID()).getCurrentVrPose().getBodyPartData(playerBodyPart);
        Vec3 direction = Conversions.toJolt(bodyPartData.getDir()).toVec3().normalized();

        try (ObjectLayerFilter olFilter = new ObjectLayerFilter() {
            @Override
            public boolean shouldCollide(int objectLayer) {
                return (objectLayer != ObjectLayer.NON_MOVING.getValue() && objectLayer != ObjectLayer.TERRAIN.getValue());
            }
        };
             BroadPhaseLayerFilter bplFilter = new BroadPhaseLayerFilter();
             BodyFilter bodyFilter = new BodyFilter();
             RRayCast ray = new RRayCast(worldGrabPoint, Op.star(REMOTE_GRAB_DISTANCE, direction));
             RayCastSettings settings = new RayCastSettings();
             AllHitCastRayCollector collector = new AllHitCastRayCollector()) {

            world.getJoltBridge().getNarrowPhaseQuery().castRay(ray, settings, collector, bplFilter, olFilter, bodyFilter);
            collector.sort(); // closest hits first

            System.out.println(worldGrabPoint + " " + direction); // todo remove and replace with visual indication

            System.out.println("111 " + System.currentTimeMillis());
            for (RayCastResult hit : collector.getHits()) {
                int grabbedBodyId = hit.getBodyId();

                Body grabbedBody = JoltBodyIndex.get(world, grabbedBodyId);

                if (grabbedBody == null || PlayerBodyDataStore.isPlayerControlledBody(player.getUUID(), grabbedBody))
                    continue;

                RVec3 hitPointOnBody;

                try (BodyLockWrite lock = new BodyLockWrite(lockInterface, grabbedBodyId)) {
                    if (!lock.succeededAndIsInBroadPhase())
                        continue;

                    com.github.stephengold.joltjni.Body grabbedJoltBody = lock.getBody();

                    if (!grabbedJoltBody.isDynamic())
                        continue;

                    hitPointOnBody = Op.minus(ray.getPointOnRay(hit.getFraction()), grabbedJoltBody.getPosition());
                    hitPointOnBody.rotateInPlace(grabbedJoltBody.getRotation().conjugated());
                }

                final GrabPoint grabPoint;
                final boolean isGrabbable = grabbedBody instanceof IGrabbable;

                if (isGrabbable) {
                    grabPoint = ((IGrabbable) grabbedBody).getRemoteGrabPoint(player, playerBodyPart, hitPointOnBody);
                } else {
                    grabPoint = new GrabPoint(hitPointOnBody, new Quat());
                }

                if (grabPoint == null)
                    continue;

                return new GrabResult(grabbedBody, null);
            }
        }

        return null;
    }

    public Constraint<FixedConstraint> attach(Body grabberBody, Body grabbedBody, RVec3Arg worldGrabPoint, Player player, PlayerBodyPart playerBodyPart) {
        ConstraintManager constraintManager = world.getConstraintManager();

        // todo replace with 6dof constraint and move all constraints to separate class
        Constraint<FixedConstraint> constraint = constraintManager.createConstraint(
                grabberBody,
                grabbedBody,
                ConstraintType.FIXED,
                settings -> {
                    settings.setSpace(EConstraintSpace.WorldSpace);
                    settings.setPoint1(worldGrabPoint);
                    settings.setPoint2(worldGrabPoint);
                }
        );

        if (grabbedBody instanceof IGrabbable grabbableBody) {
            grabbableBody.onGrab(player, grabberBody, playerBodyPart, true);
        }

        return constraint;
    }

    public GrabResult attachIfWithinReach(Player player, Body grabberBody, Body grabbedBody, PlayerBodyPart playerBodyPart) {
        ConstBodyLockInterface lockInterface = world.getJoltBridge().getBodyLockInterface();

        int grabberBodyId = getJoltBodyId(grabberBody);
        int grabbedBodyId = getJoltBodyId(grabbedBody);

        RVec3 worldGrabPoint;
        Quat grabberRotation;

        try (BodyLockRead lock = new BodyLockRead(lockInterface, grabberBodyId)) {
            ConstBody body = lock.getBody();
            if (body == null)
                return null;

            worldGrabPoint = getBodyPartGrabPointWorld(body, playerBodyPart, PlayerBodyDataStore.playerData.get(player.getUUID()).getPlayerScale());
            grabberRotation = body.getRotation();
        }

        List<ShapeIntersection> intersections = findInstantGrabCandidates(player, worldGrabPoint, grabberRotation);

        for (ShapeIntersection intersection : intersections) {
            if (intersection.bodyId() != grabbedBodyId) {
                continue;
            }

            int[] bodyIds = new int[]{grabberBodyId, grabbedBodyId};
            try (BodyLockMultiWrite lock = new BodyLockMultiWrite(lockInterface, bodyIds)) {
                com.github.stephengold.joltjni.Body grabberJoltBody = lock.getBody(0);
                com.github.stephengold.joltjni.Body grabbedJoltBody = lock.getBody(1);

                if (!grabbedJoltBody.isInBroadPhase())
                    continue;

                return tryInstantGrabCandidate(player, grabberBody, grabberJoltBody, grabbedJoltBody, playerBodyPart, intersection, worldGrabPoint);
            }
        }

        return null;
    }

    public void applyPullForce(Player player, Body grabberBody, Body grabbedBody, PlayerBodyPart playerBodyPart) {
        JoltBridge joltBridge = world.getJoltBridge();

        BodyInterface bodyInterface = joltBridge.getBodyInterfaceNoLock();
        ConstBodyLockInterface lockInterface = joltBridge.getBodyLockInterface();

        int grabbedBodyId = getJoltBodyId(grabbedBody);

        // Lock the body for modification.
        try (BodyLockMultiWrite lock = new BodyLockMultiWrite(lockInterface, getJoltBodyId(grabberBody), grabbedBodyId)) {
            com.github.stephengold.joltjni.Body grabberJoltBody = lock.getBody(0);
            com.github.stephengold.joltjni.Body grabbedJoltBody = lock.getBody(1);

            bodyInterface.activateBody(grabbedBodyId);

            // Only apply forces to valid, dynamic (simulated) objects.
            if (grabbedJoltBody.isInBroadPhase() && grabbedJoltBody.isDynamic()) {
                RVec3 worldGrabPoint = getBodyPartGrabPointWorld(grabberJoltBody, playerBodyPart, PlayerBodyDataStore.playerData.get(player.getUUID()).getPlayerScale());

                RVec3 bodyPos = grabbedJoltBody.getCenterOfMassPosition();
                RVec3 toTarget = Op.minus(worldGrabPoint, bodyPos);

                double distance = toTarget.length();

                if (distance > REMOTE_GRAB_MAX_DISTANCE) {
                    playerBodyManager.release(player, playerBodyPart);
                    return;
                }

                if (distance < 1e-4d) {
                    return;
                }

                Vec3 direction = toTarget.toVec3().normalized();

                Vec3 velocity = grabbedJoltBody.getLinearVelocity();

                float velocityAlongDirection = velocity.dot(direction);

                float forceMagnitude =
                        (float) distance * PULL_MAGNITUDE_STIFFNESS
                                - velocityAlongDirection * PULL_MAGNITUDE_DAMPING;
                float inverseMass = grabbedJoltBody.getMotionProperties().getInverseMass();

                if (inverseMass <= 0.0f) {
                    return;
                }

                forceMagnitude /= inverseMass;
                forceMagnitude = Math.max(PULL_MIN_FORCE, Math.min(PULL_MAX_FORCE, forceMagnitude));

                Vec3 force = Op.star(forceMagnitude, direction);

                grabbedJoltBody.addForce(force);
            }
        }
    }

    public boolean updatePullState(Player player, Body grabberBody, Body grabbedBody, PlayerBodyPart playerBodyPart) {
        VRPoseHistory historicalPoses = ProviderRegistry.getVrPlayerDataProvider().getPoseHistory(player);
        if (historicalPoses == null)
            return false;

        net.minecraft.world.phys.Vec3 handMovement =
                historicalPoses.netMovement(
                        playerBodyPart,
                        PULL_PREVIOUS_POSE_TICKS,
                        true
                );

        if (handMovement == null || handMovement.lengthSqr() < 1e-3d) {
            return false;
        }

        // current hand/controller position
        net.minecraft.world.phys.Vec3 handPosition = Conversions.toMinecraft(grabberBody.getPosition());

        // direction from grabbed object to hand
        net.minecraft.world.phys.Vec3 pullDirection = handPosition.subtract(Conversions.toMinecraft(grabbedBody.getPosition())).normalize();

        double pullAmount = handMovement.normalize().dot(pullDirection);

        if (pullAmount > PULL_THRESHOLD) {
            if (grabbedBody instanceof IGrabbable grabbableBody) {
                return grabbableBody.onPull(player, playerBodyPart);
            }

            return true;
        }

        return false;
    }

    /**
     * Releases any object being grabbed by the specified player's hand.
     * <p>
     * This removes the grab constraint, allowing the grabbed body to move freely again.
     * </p>
     *
     * @param playerBodyPartData the player's body part data
     * @return {@code true} if the body was successfully released, {@code false} otherwise
     */
    public boolean release(Player player, Body grabberBody, Body grabbedBody, PlayerBodyPart playerBodyPart, PlayerBodyPartData playerBodyPartData) {
        if (grabberBody == null || grabbedBody == null) {
            return true; // bodies no longer exists, returning true, so PlayerBodyManager remove grab data from datastore
        }

        if (grabbedBody instanceof IGrabbable grabbableBody) {
            boolean isReleaseAllowed = grabbableBody.canRelease(player, playerBodyPart);
            if (!isReleaseAllowed) {
                return false;
            }
        }

        // todo: stop ignoring collisions between grabber and grabbed bodies once Interactivity supports body pairs ignoring

        UUID constraintId = playerBodyPartData.grabData().constraintId();
        boolean isGrabConstraint = constraintId != null;

        if (isGrabConstraint) {
            Constraint<?> constraint = world.getConstraintManager().getConstraint(constraintId);
            if (constraint != null)
                world.getConstraintManager().removeConstraint(constraint);
        }

        if (grabbedBody instanceof IGrabbable grabbableBody) {
            grabbableBody.onRelease(player, grabberBody, playerBodyPart, isGrabConstraint);
        }

        return true;
    }

    /**
     * Checks is any body around player can be grabbed.
     * Used to predict if player can grab body in {@link KeyMappingHandlingMixin} to prevent other grip binds to be called.
     *
     * @return is any body around player can be grabbed.
     */
    public static boolean canGrabClient(PlayerBodyPart playerBodyPart) {
        // todo: rework using approximate body shapes instead center distance
        if (ClientPlayerBodyDataStore.currentPose == null)
            return false;

        Vector3fc localGrabOffset = playerBodyPart.getGrabPointVec3f();
        VRBodyPartData bodyPartData = ClientPlayerBodyDataStore.currentPose.getBodyPartData(playerBodyPart);
        if (bodyPartData != null) {
            Quaternionf targetRot = new Quaternionf(bodyPartData.getRotation());

            Vector3f controllerPos = bodyPartData.getPos().toVector3f();
            Vector3f offset = new Vector3f(localGrabOffset);
            targetRot.transform(offset);

            Vector3f targetPos = controllerPos.add(offset);

            for (Body body : InteractivityClientUtils.bodiesAround(targetPos.x, targetPos.y, targetPos.z, GRAB_RADIUS)) {
                if (!ClientPlayerBodyDataStore.isLocalPlayerBody(body)) {
                    return true;
                }
            }
        }

        return false;
    }

    private int getJoltBodyId(Body body) {
        return world.getBodyManager().getJoltBodyId(body);
    }

    private RVec3 getBodyPartGrabPointWorld(ConstBody body, PlayerBodyPart playerBodyPart, float scale) {
        return PlayerBodyPartTransforms.getGrabPointRotatedWorld(body.getPosition(), body.getRotation(), playerBodyPart, scale);
    }
}
