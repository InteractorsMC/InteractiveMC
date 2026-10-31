/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.vr.provider.visor;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.util.InteractiveMCIdentifier;
import org.clwn.interactivemc.core.util.platform.Services;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.api.common.addon.ComponentRegistries;
import org.vmstudio.visor.api.common.addon.VisorAddon;

public class InteractiveMCVisorAddon implements VisorAddon {
    @Override
    public void onAddonLoad() {
        if (Services.PLATFORM.isClientEnvironment()) {
            clientInit();
        }

        ComponentRegistries registries = VisorAPI.addonManager().getRegistries();
        registries.vrBodyTypes().registerComponent(new InvisibleVisorPlayerBodyType(this));
        VisorAPI.eventBus().registerListener(this, new VisorEventListener());
    }

    private void clientInit() {
        ComponentRegistries registries = VisorAPI.addonManager().getRegistries();
        VRActionSet gameActions = registries.actionSets().getComponent("game");
        if (gameActions == null) {
            InteractiveMC.LOGGER.error("Could not register grab controls: Visor game action set is missing");
        } else {
            for (HandType hand : HandType.values()) {
                GrabAction grabAction = new GrabAction(gameActions, hand);
                TriggerTouchAction triggerTouchAction = new TriggerTouchAction(gameActions, hand);
                TriggerPressAction triggerPressAction = new TriggerPressAction(gameActions, hand, triggerTouchAction);
                triggerTouchAction.setPressAction(triggerPressAction);
                gameActions.addKeyAction(grabAction);
                gameActions.addKeyAction(triggerTouchAction);
                gameActions.addKeyAction(triggerPressAction);
            }
            PoseUpdateTask poseUpdateTask = new PoseUpdateTask(this);
            registries.tasks().registerComponent(poseUpdateTask);
        }
    }

    @Override
    public @NotNull String getAddonId() {
        return "interactivemc";
    }

    @Override
    public @NotNull Component getAddonName() {
        return InteractiveMCIdentifier.getTranslation("visor.addon.name");
    }

    @Override
    public String getModId() {
        return "interactivemc";
    }

    @Override
    public @Nullable Screen createAddonSettingsScreen(@NotNull Screen backScreen) {
        return MidnightConfig.getScreen(backScreen, InteractiveMC.MOD_ID);
    }
}
