/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package org.clwn.interactivemc.util.input;

import net.minecraft.client.KeyMapping;
import org.clwn.interactivemc.body.player.PlayerBodyPart;
import org.clwn.interactivemc.body.player.interaction.TriggerState;
import org.clwn.interactivemc.body.player.packet.C2SGrabPacket;
import org.clwn.interactivemc.body.player.packet.C2SReleasePacket;
import org.clwn.interactivemc.body.player.packet.C2STriggerStatePacket;
import org.clwn.interactivemc.body.player.store.ClientPlayerBodyDataStore;
import org.clwn.interactivity.api.InteractivityAPI;

public class InputHandler {
    /**
     * Sends packet to the server to grab an object using the specified playerBodyPart.
     *
     * @param playerBodyPart the playerBodyPart attempting to grab
     */
    public static void attemptGrab(PlayerBodyPart playerBodyPart) {
        InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(new C2SGrabPacket(playerBodyPart));
    }

    /**
     * Sends a release packet to the server to remove the grab constraint.
     *
     * @param playerBodyPart the playerBodyPart to release
     */
    public static void attemptRelease(PlayerBodyPart playerBodyPart) {
        InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(new C2SReleasePacket(playerBodyPart));
    }

    public static void updateTriggerState(PlayerBodyPart playerBodyPart, TriggerState triggerState) {
        TriggerState previousTriggerState = ClientPlayerBodyDataStore.triggerStates.put(playerBodyPart, triggerState);

        if (!triggerState.equals(previousTriggerState)) {
            InteractivityAPI.getInstance().getNetworkManager().sendPacketToServer(new C2STriggerStatePacket(playerBodyPart, triggerState));
        }
    }

    public static TriggerState getTriggerState(PlayerBodyPart playerBodyPart) {
        return ClientPlayerBodyDataStore.triggerStates.get(playerBodyPart);
    }
}
