/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.vr.provider.visor;

import org.clwn.interactivemc.api.body.PlayerBodyPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRBodyPartDataImpl;
import org.clwn.interactivemc.api.vr.VRPoseImpl;
import org.clwn.interactivity.api.util.math.Conversions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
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
            float playerScale
            ) {

        // todo: base pose (probably inside handler and not here actually)
        VRBodyPartData fallback = null;

        Map<PlayerBodyPart, VRBodyPartData> map = new EnumMap<>(PlayerBodyPart.class);

        map.put(handToBodyPart(HandType.MAIN), toInteractivemcType(pose.getHand(HandType.MAIN)));
        map.put(handToBodyPart(HandType.OFFHAND), toInteractivemcType(pose.getHand(HandType.OFFHAND)));

        map.put(PlayerBodyPart.HEAD, toInteractivemcType(pose.getHmd()));
        map.put(PlayerBodyPart.WAIST, toInteractivemcType(pose.getTrackers().getWaist(), fallback));

        map.put(PlayerBodyPart.RIGHT_SHOULDER, toInteractivemcType(pose.getTrackers().getRightElbow(), fallback));
        map.put(PlayerBodyPart.RIGHT_HIP, toInteractivemcType(pose.getTrackers().getRightKnee(), fallback));
        map.put(PlayerBodyPart.RIGHT_SHIN, toInteractivemcType(pose.getTrackers().getRightFoot(), fallback));

        map.put(PlayerBodyPart.LEFT_SHOULDER, toInteractivemcType(pose.getTrackers().getLeftElbow(), fallback));
        map.put(PlayerBodyPart.LEFT_HIP, toInteractivemcType(pose.getTrackers().getLeftKnee(), fallback));
        map.put(PlayerBodyPart.LEFT_SHIN, toInteractivemcType(pose.getTrackers().getLeftFoot(), fallback));

        return new VRPoseImpl(
                map,
                isLeftHanded,
                playerScale
        );
    }

    public static VRBodyPartData toInteractivemcType(@Nullable VRPose pose, VRBodyPartData fallback) {
        if (pose == null) {
            return fallback;
        }

        return toInteractivemcType(pose);
    }

    public static VRBodyPartData toInteractivemcType(@NotNull VRPose pose) {
        return new VRBodyPartDataImpl(
                Conversions.toJolt(pose.getPositionVec3()),
                Conversions.toJolt(pose.getRotation().getNormalizedRotation(new Quaternionf())),
                Conversions.toJolt(pose.getDirectionVec3().toVector3f())
                );
    }
}
