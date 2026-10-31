/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.vr.provider.visor;

import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.RVec3;
import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRBodyPartDataImpl;
import org.clwn.interactivemc.api.vr.VRPoseImpl;
import org.clwn.interactivity.api.util.math.Conversions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.player.VRPlayerPose;
import org.vmstudio.visor.api.common.player.VRPose;

import java.util.EnumMap;
import java.util.Map;

public class VisorConversions {
    public static PlayerBodyPart handToBodyPart(HandType hand) {
        return hand == HandType.MAIN ? PlayerBodyPart.RIGHT_FOREARM : PlayerBodyPart.LEFT_FOREARM;
    }

    public static org.clwn.interactivemc.api.vr.VRPose toInteractivemcType(
            VRPlayerPose pose,
            boolean isLeftHanded,
            @Nullable Vector3f relativeTo
            ) {
        if (relativeTo == null) {
            relativeTo = new Vector3f(0, 0, 0);
        }

        // todo
        VRBodyPartData fallback = new VRBodyPartData() {
            @Override
            public RVec3Arg getPosition() {
                return new RVec3();
            }

            @Override
            public QuatArg getRotation() {
                return new Quat();
            }

            @Override
            public Vec3Arg getDirection() {
                return new Vec3();
            }
        };

        Map<PlayerBodyPart, VRBodyPartData> map = new EnumMap<>(PlayerBodyPart.class);

        map.put(handToBodyPart(HandType.MAIN), toInteractivemcType(pose.getHand(HandType.MAIN), relativeTo));
        map.put(handToBodyPart(HandType.OFFHAND), toInteractivemcType(pose.getHand(HandType.OFFHAND), relativeTo));
        map.put(PlayerBodyPart.WAIST, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.RIGHT_SHOULDER, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.RIGHT_FOREARM, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.RIGHT_HIP, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.RIGHT_SHIN, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.LEFT_SHOULDER, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.LEFT_FOREARM, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.LEFT_HIP, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));
        map.put(PlayerBodyPart.LEFT_SHIN, toInteractivemcType(pose.getTrackers().getWaist(), relativeTo, fallback));

        return new VRPoseImpl(
                map,
                isLeftHanded,
                pose.getWorldScale()
        );
    }

    public static VRBodyPartData toInteractivemcType(@Nullable VRPose pose, Vector3f relativeTo, VRBodyPartData fallback) {
        if (pose == null) {
            return fallback;
        }

        return toInteractivemcType(pose, relativeTo);
    }

    public static VRBodyPartData toInteractivemcType(@NotNull VRPose pose, Vector3f relativeTo) {
        return new VRBodyPartDataImpl(
                Conversions.toJolt(pose.getPositionVec3()),
                Conversions.toJolt(pose.getRotation().getNormalizedRotation(new Quaternionf())),
                Conversions.toJolt(pose.getDirectionVec3().toVector3f())
                );
    }
}
