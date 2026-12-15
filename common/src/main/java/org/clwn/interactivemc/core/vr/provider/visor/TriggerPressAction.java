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
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivemc.core.InteractiveMC;
import org.clwn.interactivemc.core.vr.provider.visor.mixin.VRActionButtonAccessor;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionButton;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.core.client.input.actions.ActionLeftMouse;

import java.util.Map;

public class TriggerPressAction extends VRActionButton {
    public static final String MAINHAND_ID = "interactivemc_mtrigger";
    public static final String OFFHAND_ID = "interactivemc_otrigger";
    private final HandType hand;
    private final TriggerTouchAction touchAction;
    private final ActionLeftMouse leftMouse;

    public TriggerPressAction(@NotNull VRActionSet actionSet, @NotNull HandType hand, TriggerTouchAction touchAction, ActionLeftMouse leftMouse) {
        super(
                actionSet,
                hand == HandType.MAIN ? MAINHAND_ID : OFFHAND_ID
        );
        this.hand = hand;
        this.touchAction = touchAction;
        this.leftMouse = leftMouse;
    }

    public @NotNull HandType getHand() {
        return this.hand;
    }

    @Override
    protected void onPress() {
        if (VisorDataProvider.INSTANCE.triggerStateUpdateListener.onTriggerStateUpdate(VisorConversions.handToBodyPart(hand), TriggerState.PRESS)) {
            return;
        }

        ((VRActionButtonAccessor) leftMouse).invokeOnPress();
    }

    @Override
    protected void onRelease() {
        if (touchAction.isPressed()) {
            VisorDataProvider.INSTANCE.triggerStateUpdateListener.onTriggerStateUpdate(VisorConversions.handToBodyPart(hand), TriggerState.TOUCH);
        } else {
            VisorDataProvider.INSTANCE.triggerStateUpdateListener.onTriggerStateUpdate(VisorConversions.handToBodyPart(hand), TriggerState.RELEASE);
        }

        ((VRActionButtonAccessor) leftMouse).invokeOnRelease();
    }

    @Override
    public @NotNull Map<VRInteractionProfileType, ActionBinding> getDefaultBindings() {
        return Map.of(
                VRInteractionProfileType.OCULUS_TOUCH, hand == HandType.MAIN ? new ActionBinding(OculusTouchProfile.BUTTON_TRIGGER_RIGHT, OculusTouchProfile.BUTTON_TRIGGER_LEFT) : new ActionBinding(OculusTouchProfile.BUTTON_TRIGGER_LEFT, OculusTouchProfile.BUTTON_TRIGGER_RIGHT),
                VRInteractionProfileType.VALVE_INDEX, hand == HandType.MAIN ? new ActionBinding(ValveIndexProfile.BUTTON_TRIGGER_RIGHT, ValveIndexProfile.BUTTON_TRIGGER_LEFT) : new ActionBinding(ValveIndexProfile.BUTTON_TRIGGER_LEFT, ValveIndexProfile.BUTTON_TRIGGER_RIGHT)
        );
    }

    @Override
    public @NotNull Component getName() {
        return hand == HandType.MAIN ? InteractiveMC.translation("key.mtrigger") : InteractiveMC.translation("key.otrigger");
    }
}
