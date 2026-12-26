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
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;
import org.clwn.interactivemc.api.vr.HeldItemPose;
import org.clwn.interactivemc.api.vr.VRBodyPartData;
import org.clwn.interactivemc.api.vr.VRDataProvider;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivity.api.util.math.Conversions;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.player.VRLocalPlayer;
import org.vmstudio.visor.api.client.player.body.VRBodyType;
import org.vmstudio.visor.api.client.player.pose.PlayerPoseType;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.settings.enums.HeightAdjustment;
import org.vmstudio.visor.api.client.settings.enums.HeightMode;
import org.vmstudio.visor.api.common.player.VRPlayer;
import org.vmstudio.visor.api.common.player.VisorPlayer;
import org.vmstudio.visor.core.client.settings.VRClientSettingsManager;

import java.util.List;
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
    public List<Component> getRecommendedSettings() {
        return List.of(
                InteractiveMC.translation("recommended.visor.body"),
                InteractiveMC.translation("recommended.visor.height_mode"),
                InteractiveMC.translation("recommended.visor.height_adjustment")
        );
    }

    @Override
    public void applyRecommendedSettings() {
        VRLocalPlayer localPlayer = VisorAPI.client().getVRLocalPlayer();
        VRBodyType bodyType = VisorAPI.addonManager().getRegistries().vrBodyTypes().getComponent(InvisibleVisorPlayerBodyType.ID);
        if (bodyType != null && localPlayer.isBodyChangeable()) {
            localPlayer.setBodyType(bodyType);
        }

        VRClientSettings.setDefaultVrBody(InvisibleVisorPlayerBodyType.ID);
        VRClientSettings.setHeightMode(HeightMode.REAL_SIZE);
        VRClientSettings.setHeightAdjustment(HeightAdjustment.CAMERA_OFFSET);
        VRClientSettingsManager.instance.saveOptions();
    }

    @Override
    public HeldItemPose getHeldItemPose() {
        return VisorHeldItemPose.INSTANCE;
    }
}
