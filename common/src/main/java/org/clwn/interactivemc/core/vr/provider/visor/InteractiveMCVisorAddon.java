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
import org.clwn.interactivemc.core.util.platform.Services;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.VisorAPI;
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

    /**
     * @see org.clwn.interactivemc.core.vr.provider.visor.mixin.GameActionSetMixin
     */
    private void clientInit() {
        ComponentRegistries registries = VisorAPI.addonManager().getRegistries();

        // action keys register happens in mixin

        PoseUpdateTask poseUpdateTask = new PoseUpdateTask(this);
        registries.tasks().registerComponent(poseUpdateTask);
    }

    @Override
    public @NotNull String getAddonId() {
        return "interactivemc";
    }

    @Override
    public @NotNull Component getAddonName() {
        return InteractiveMC.translation("name");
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
