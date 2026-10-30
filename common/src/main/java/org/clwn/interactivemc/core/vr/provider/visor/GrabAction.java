/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.vr.provider.visor;

import me.phoenixra.atumvr.api.input.profile.VRInteractionProfileType;
import me.phoenixra.atumvr.api.input.profile.types.OculusTouchProfile;
import me.phoenixra.atumvr.api.input.profile.types.ValveIndexProfile;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.core.util.InteractiveMCIdentifier;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionKey;
import org.vmstudio.visor.api.common.HandType;

import java.util.Map;

public class GrabAction extends VRActionKey {
    public static final String MAIN_HAND_ID = "interactivemc_mgrab";
    public static final String OFF_HAND_ID = "interactivemc_ograb";
    private final HandType hand;

    public GrabAction(@NotNull VRActionSet actionSet, @NotNull HandType hand) {
        super(
                hand == HandType.MAIN ? MAIN_HAND_ID : OFF_HAND_ID,
                actionSet,
                '\ue000',
                hand == HandType.MAIN ? InteractiveMCIdentifier.getTranslationKey("key.mgrab") : InteractiveMCIdentifier.getTranslationKey("key.ograb")
        );
        this.hand = hand;
    }

    public @NotNull HandType getHand() {
        return this.hand;
    }

    @Override
    protected void onPress() {
        VisorDataProvider.INSTANCE.gripStateUpdateListener.onGripStateUpdate(VisorConversions.handToBodyPart(hand), GripState.PRESS);
    }

    @Override
    protected void onRelease() {
        VisorDataProvider.INSTANCE.gripStateUpdateListener.onGripStateUpdate(VisorConversions.handToBodyPart(hand), GripState.RELEASE);
    }

    @Override
    public @NotNull Map<VRInteractionProfileType, ActionBinding> getDefaultBindings() {
        return Map.of(
                VRInteractionProfileType.OCULUS_TOUCH, hand == HandType.MAIN ? new ActionBinding(OculusTouchProfile.BUTTON_GRIP_RIGHT, OculusTouchProfile.BUTTON_GRIP_LEFT) : new ActionBinding(OculusTouchProfile.BUTTON_GRIP_LEFT, OculusTouchProfile.BUTTON_GRIP_RIGHT),
                VRInteractionProfileType.VALVE_INDEX, hand == HandType.MAIN ? new ActionBinding(ValveIndexProfile.BUTTON_GRIP_FORCE_RIGHT, ValveIndexProfile.BUTTON_GRIP_FORCE_LEFT) : new ActionBinding(ValveIndexProfile.BUTTON_GRIP_FORCE_LEFT, ValveIndexProfile.BUTTON_GRIP_FORCE_RIGHT)
        );
    }
}
