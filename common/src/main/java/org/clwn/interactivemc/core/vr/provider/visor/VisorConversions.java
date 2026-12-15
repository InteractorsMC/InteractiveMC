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
import com.github.stephengold.joltjni.operator.Op;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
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
    public static PlayerAvatarPart handToBodyPart(HandType hand) {
        return hand == HandType.MAIN ? PlayerAvatarPart.RIGHT_WRIST : PlayerAvatarPart.LEFT_WRIST;
    }

    public static org.clwn.interactivemc.api.vr.VRPose toInteractivemcType(
            VRPlayerPose pose,
            boolean isLeftHanded,
            float playerScale
    ) {

        // todo: base pose (probably inside handler and not here actually)
        VRBodyPartData fallback = null;

        Map<PlayerAvatarPart, VRBodyPartData> map = new EnumMap<>(PlayerAvatarPart.class);

        map.put(handToBodyPart(HandType.MAIN), toInteractivemcType(pose.getHand(HandType.MAIN)));
        map.put(handToBodyPart(HandType.OFFHAND), toInteractivemcType(pose.getHand(HandType.OFFHAND)));

        map.put(PlayerAvatarPart.HEAD, toInteractivemcType(pose.getHmd()));
        VRPose waistPose = pose.getTrackers().getWaist();
        map.put(PlayerAvatarPart.WAIST, toInteractivemcType(waistPose, fallback));

        map.put(PlayerAvatarPart.RIGHT_SHOULDER, toInteractivemcType(pose.getTrackers().getRightElbow(), fallback));
        map.put(PlayerAvatarPart.RIGHT_HIP, toInteractivemcType(pose.getTrackers().getRightKnee(), fallback));
        map.put(PlayerAvatarPart.RIGHT_SHIN, toInteractivemcType(pose.getTrackers().getRightFoot(), fallback));

        map.put(PlayerAvatarPart.LEFT_SHOULDER, toInteractivemcType(pose.getTrackers().getLeftElbow(), fallback));
        map.put(PlayerAvatarPart.LEFT_HIP, toInteractivemcType(pose.getTrackers().getLeftKnee(), fallback));
        map.put(PlayerAvatarPart.LEFT_SHIN, toInteractivemcType(pose.getTrackers().getLeftFoot(), fallback));

        // pose origin is center point of tracking, so it's not applicable here
        VRBodyPartData originPartData = map.get(waistPose != null ? PlayerAvatarPart.WAIST : PlayerAvatarPart.HEAD);
        RVec3Arg originPosition = new RVec3(originPartData.getPosition()).setY(pose.getOrigin().y());

        QuatArg rotation = originPartData.getRotation();
        float yaw = 2f * (float) Math.atan2(rotation.getY(), rotation.getW());
        Quat originRotation = new Quat(
                0f,
                (float) Math.sin(yaw / 2f),
                0f,
                (float) Math.cos(yaw / 2f)
        );

        return new VRPoseImpl(
                map,
                isLeftHanded,
                playerScale,
                Op.plus(
                        originPosition,
                        Op.star(originRotation, new Vec3(0f, 0f, 0.15f))
                )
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
