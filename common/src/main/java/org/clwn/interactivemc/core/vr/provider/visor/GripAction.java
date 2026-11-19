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
import net.minecraft.network.chat.Component;
import org.clwn.interactivemc.api.interaction.GripState;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.vr.provider.visor.mixin.VRActionButtonAccessor;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionButton;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.core.client.input.actions.game.GameActionHotBar;

import java.util.Map;

public class GripAction extends VRActionButton {
    public static final String MAIN_HAND_ID = "interactivemc_mgrab";
    public static final String OFF_HAND_ID = "interactivemc_ograb";
    private final HandType hand;
    private final GameActionHotBar gameActionHotBar;
    private boolean consumed;

    public GripAction(@NotNull VRActionSet actionSet, @NotNull HandType hand, GameActionHotBar gameActionHotBar) {
        super(
                actionSet,
                hand == HandType.MAIN ? MAIN_HAND_ID : OFF_HAND_ID
        );
        this.hand = hand;
        this.gameActionHotBar = gameActionHotBar;
    }

    public @NotNull HandType getHand() {
        return this.hand;
    }

    @Override
    protected void onPress() {
        if (VisorDataProvider.INSTANCE.gripStateUpdateListener.onGripStateUpdate(VisorConversions.handToBodyPart(hand), GripState.PRESS)) {
            consumed = true;
            return;
        }

        ((VRActionButtonAccessor) gameActionHotBar).invokeOnPress();
    }

    @Override
    protected void onRelease() {
        VisorDataProvider.INSTANCE.gripStateUpdateListener.onGripStateUpdate(VisorConversions.handToBodyPart(hand), GripState.RELEASE);

        if (consumed) {
            return;
        }

        ((VRActionButtonAccessor) gameActionHotBar).invokeOnRelease();
    }

    @Override
    public @NotNull Component getName() {
        return hand == HandType.MAIN ? InteractiveMC.translation("key.mgrab") : InteractiveMC.translation("key.ograb");
    }

    @Override
    public @NotNull Map<VRInteractionProfileType, ActionBinding> getDefaultBindings() {
        return Map.of(
                VRInteractionProfileType.OCULUS_TOUCH, hand == HandType.MAIN ? new ActionBinding(OculusTouchProfile.BUTTON_GRIP_RIGHT, OculusTouchProfile.BUTTON_GRIP_LEFT) : new ActionBinding(OculusTouchProfile.BUTTON_GRIP_LEFT, OculusTouchProfile.BUTTON_GRIP_RIGHT),
                VRInteractionProfileType.VALVE_INDEX, hand == HandType.MAIN ? new ActionBinding(ValveIndexProfile.BUTTON_GRIP_FORCE_RIGHT, ValveIndexProfile.BUTTON_GRIP_FORCE_LEFT) : new ActionBinding(ValveIndexProfile.BUTTON_GRIP_FORCE_LEFT, ValveIndexProfile.BUTTON_GRIP_FORCE_RIGHT)
        );
    }
}
