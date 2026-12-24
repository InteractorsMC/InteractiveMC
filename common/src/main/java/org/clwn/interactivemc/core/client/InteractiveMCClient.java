/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.clwn.interactivemc.api.vr.VRPose;
import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.core.body.PlayerAvatarManagerImpl;
import org.clwn.interactivemc.core.client.input.InputManager;
import org.clwn.interactivemc.core.network.packet.c2s.FrameVRPosePacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.client.physics.world.ClientPhysicsWorld;
import org.clwn.interactivity.api.client.physics.world.IntegratedPhysicsWorld;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.event.PhysicsTickEvent;
import org.clwn.interactivity.core.client.event.lifecycle.ClientLevelLifecycleEvents;
import org.vmstudio.visor.api.VisorAPI;

public class InteractiveMCClient {
    public static void init() {
        InteractivityAPI.getInstance().getEventBus().registerListener(InteractiveMCClient.class, false);

        InputManager.init();

        ClientLevelLifecycleEvents.LEVEL_LOAD_EVENT.subscribe(event ->
                VRProvider.CURRENT_VR_PROVIDER.getDataProvider().startPoseUpdate(
                        vrPose -> {
                            ClientPhysicsWorld physicsWorld = InteractivityClientAPI.getInstance().getClientPhysicsPipeline().getCurrentClientPhysicsWorld();

                            // If physics world is integrated, we can query position on pre tick instead, in hope to make input more responsive.
                            if (!(physicsWorld instanceof IntegratedPhysicsWorld)) {
                                InteractivityAPI.getInstance()
                                        .getNetworkManager()
                                        .sendPacketToServer(new FrameVRPosePacket(new FilteredVRPose(vrPose)));
                            }
                        })
        );

        ClientLevelLifecycleEvents.LEVEL_UNLOAD_EVENT.subscribe(event ->
                VRProvider.CURRENT_VR_PROVIDER.getDataProvider().stopPoseUpdate()
        );
    }

    @SubscribeEvent
    public static void onPreTick(PhysicsTickEvent.PreTick event) {
        // todo: make same for client predicted worlds once they are implemented
        if (event.getPhysicsWorld() instanceof IntegratedPhysicsWorld integratedPhysicsWorld && VisorAPI.clientState().stateMode().isActive()) {
            Player player = Minecraft.getInstance().player;

            if (player == null) {
                // player is not initialized yet
                return;
            }

            Player serverPlayer = integratedPhysicsWorld
                    .getServerLevel()
                    .getPlayerByUUID(player.getUUID());

            if (serverPlayer == null) {
                // might be on different level
                return;
            }

            VRPose vrPose = VRProvider.CURRENT_VR_PROVIDER.getDataProvider().getPlayerPose(player);

            PlayerAvatarManagerImpl.INSTANCE.applyTrackingData(
                    serverPlayer,
                    vrPose
            );
        }
    }
}
