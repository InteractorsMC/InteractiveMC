/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRDataProvider;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivity.api.util.math.Conversions;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.player.VRLocalPlayer;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.common.player.VRPlayer;
import org.vmstudio.visor.api.common.player.VisorPlayer;

import java.util.function.Consumer;

public class VisorDataProvider implements VRDataProvider {
    public static VisorDataProvider INSTANCE = new VisorDataProvider();

    TriggerStateUpdateListener triggerStateUpdateListener;
    GripStateUpdateListener gripStateUpdateListener;
    Consumer<VRPose> vrPoseUpdateListener;

    public static VRPose getLocalPlayerRenderPose() {
        VRLocalPlayer localPlayer = VisorAPI.client().getVRLocalPlayer();
        return VisorConversions.toInteractivemcType(localPlayer.getPoseData(PlayerPoseType.RENDER), localPlayer.isLeftHanded(), localPlayer.getFullHeightScale());
    }

    @Override
    public VRPose getPlayerPose(Player player) {
        if (player.isLocalPlayer()) {
            return getLocalPlayerRenderPose();
        }

        VisorPlayer visorPlayer = VisorAPI.getVisorPlayer(player);

        if (!(visorPlayer instanceof VRPlayer vrPlayer)) {
            return new VRPose() { // todo: make this solution actually work
                @Override
                public VRBodyPartData getBodyPartData(PlayerAvatarPart bodyPart) {
                    return new VRBodyPartData() {
                        @Override
                        public RVec3Arg getPosition() {
                            return Conversions.toJolt(player.position());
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
                }

                @Override
                public boolean isLeftHanded() {
                    return false;
                }

                @Override
                public float getPlayerScale() {
                    return 1.0f;
                }

                @Override
                public RVec3Arg getOrigin() {
                    return Conversions.toJolt(player.position());
                }
            };
        }
        return VisorConversions.toInteractivemcType(vrPlayer.getPoseData(), vrPlayer.isLeftHanded(), vrPlayer.getFullHeightScale());
    }

    @Override
    public void init() {
        VisorAPI.registerAddon(new InteractiveMCVisorAddon());
    }

    @Override
    public void initClient(TriggerStateUpdateListener triggerStateUpdateListener, GripStateUpdateListener gripStateUpdateListener) {
        this.triggerStateUpdateListener = triggerStateUpdateListener;
        this.gripStateUpdateListener = gripStateUpdateListener;
    }

    @Override
    public void startPoseUpdate(Consumer<VRPose> vrPoseUpdateListener) {
        this.vrPoseUpdateListener = vrPoseUpdateListener;
    }

    @Override
    public void stopPoseUpdate() {

    }

    @Override
    public boolean shouldPullBeTriggered(Player player) {
        return false;
    }
}
