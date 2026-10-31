/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor;

import org.clwn.interactivemc.core.event.player.PlayerLifecycleEvents;
import org.vmstudio.visor.api.common.eventbus.listener.VREventHandler;
import org.vmstudio.visor.api.common.eventbus.listener.VREventListener;
import org.vmstudio.visor.api.server.events.VisorPlayerJoinedVREvent;

public class VisorEventListener implements VREventListener {
    @VREventHandler
    public void onPlayerJoin(VisorPlayerJoinedVREvent event) {
        System.out.println("player join");
        PlayerLifecycleEvents.spawnPlayer(event.getPlayer().getMcPlayer());
    }
}
