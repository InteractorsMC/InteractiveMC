/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.config;

import eu.midnightdust.lib.config.MidnightConfig;
import org.clwn.interactivemc.api.body.PlayerAvatarPart;

/**
 * The main config class for the mod.
 * <p>
 * Config screens are created with {@link MidnightConfig#getScreen}.
 *
 * @author timtaran
 */
public class InteractiveMCConfig extends MidnightConfig {
    public static final String CLIENT = "client";

    @Hidden
    @Entry(category = CLIENT)
    public static boolean welcomeScreenShown = false;

    @Entry(category = CLIENT)
    public static boolean trackWaist = true;

    @Entry(category = CLIENT)
    public static boolean trackRightShoulder = true;

    @Entry(category = CLIENT)
    public static boolean trackRightForearm = true;

    @Entry(category = CLIENT)
    public static boolean trackRightHip = true;

    @Entry(category = CLIENT)
    public static boolean trackRightShin = true;

    @Entry(category = CLIENT)
    public static boolean trackLeftShoulder = true;

    @Entry(category = CLIENT)
    public static boolean trackLeftForearm = true;

    @Entry(category = CLIENT)
    public static boolean trackLeftHip = true;

    @Entry(category = CLIENT)
    public static boolean trackLeftShin = true;

    public static boolean isTrackingEnabled(PlayerAvatarPart bodyPart) {
        return switch (bodyPart) {
            case HEAD, RIGHT_WRIST, LEFT_WRIST -> true;
            case WAIST -> trackWaist;
            case RIGHT_SHOULDER -> trackRightShoulder;
            case RIGHT_FOREARM -> trackRightForearm;
            case RIGHT_HIP -> trackRightHip;
            case RIGHT_SHIN -> trackRightShin;
            case LEFT_SHOULDER -> trackLeftShoulder;
            case LEFT_FOREARM -> trackLeftForearm;
            case LEFT_HIP -> trackLeftHip;
            case LEFT_SHIN -> trackLeftShin;
        };
    }
}
