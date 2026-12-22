/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.client.input;

import com.github.stephengold.joltjni.readonly.ConstBodyLockInterfaceLocking;
import net.minecraft.client.Minecraft;
import org.clwn.interactivemc.api.body.PlayerAvatarBody;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.api.vr.VRProvider;
import org.clwn.interactivemc.core.client.interaction.ClientPlayerInteractionManager;
import org.clwn.interactivemc.core.interaction.grab.GrabHandler;
import org.clwn.interactivemc.core.network.packet.c2s.GripStatePacket;
import org.clwn.interactivemc.core.network.packet.c2s.TriggerStatePacket;
import org.clwn.interactivity.api.InteractivityAPI;
import org.clwn.interactivity.api.client.InteractivityClientAPI;
import org.clwn.interactivity.api.client.physics.world.ClientPhysicsWorld;
import org.clwn.interactivity.api.event.SubscribeEvent;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.event.body.BodyLifecycleEvent;

public class InputManager {
    public static void init() {
        InteractivityAPI.getInstance().getEventBus().registerListener(InputManager.class, false);
        VRProvider.CURRENT_VR_PROVIDER.getDataProvider().initClient(
                (playerAvatarPart, triggerState) -> {
                    InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(
                            new TriggerStatePacket(playerAvatarPart, triggerState)
                    );
                    return ClientPlayerInteractionManager.getState(playerAvatarPart).getGrabbedBody() != null;
                },
                (playerAvatarPart, gripState) -> {
                    InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(
                            new GripStatePacket(playerAvatarPart, gripState)
                    );
                    if (gripState == GripState.RELEASE) {
                        return true;
                    }

                    ClientPhysicsWorld physicsWorld = InteractivityClientAPI.getInstance().getClientPhysicsPipeline().getCurrentClientPhysicsWorld();
                    try (ConstBodyLockInterfaceLocking lockInterface = physicsWorld.getJoltBridge().getBodyLockInterface()) {
                        Body body = ClientPlayerInteractionManager.getState(playerAvatarPart).getBody();

                        if (body == null) {
                            return false;
                        }

                        if (GrabHandler.findInstantGrabCandidates(
                                physicsWorld,
                                lockInterface,
                                Minecraft.getInstance().player.getUUID(),
                                (Body & PlayerAvatarBody) body
                        ).isEmpty()) {
                            return !GrabHandler.findRemoteGrabCandidates(
                                    physicsWorld,
                                    lockInterface,
                                    Minecraft.getInstance().player.getUUID(),
                                    (Body & PlayerAvatarBody) body
                            ).isEmpty();
                        }

                        return true;
                    }
                }
        );
    }

    @SubscribeEvent
    public static void onBodyAdded(BodyLifecycleEvent.Added event) {
        if (event.getBody() instanceof PlayerAvatarBody playerAvatarBody && playerAvatarBody.getPlayerId().equals(Minecraft.getInstance().player.getUUID())) {
            ClientPlayerInteractionManager.getState(playerAvatarBody.getAvatarPart()).setBody(event.getBody());
        }
    }

    @SubscribeEvent
    public static void onBodyRemoved(BodyLifecycleEvent.Removed event) {
        if (event.getBody() instanceof PlayerAvatarBody playerAvatarBody && playerAvatarBody.getPlayerId().equals(Minecraft.getInstance().player.getUUID())) {
            ClientPlayerInteractionManager.getState(playerAvatarBody.getAvatarPart()).reset();
        }
    }
}
