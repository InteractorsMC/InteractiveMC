/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivemc.core.vr.provider.visor;

import lombok.Getter;
import me.phoenixra.atumvr.api.input.profile.VRInteractionProfileType;
import me.phoenixra.atumvr.api.input.profile.types.OculusTouchProfile;
import me.phoenixra.atumvr.api.input.profile.types.ValveIndexProfile;
import net.minecraft.network.chat.Component;
import org.clwn.interactivemc.api.interaction.TriggerState;
import org.clwn.interactivemc.core.InteractiveMC;
import org.jetbrains.annotations.NotNull;
import org.vmstudio.visor.api.client.input.action.ActionBinding;
import org.vmstudio.visor.api.client.input.action.VRActionSet;
import org.vmstudio.visor.api.client.input.action.framework.VRActionButton;
import org.vmstudio.visor.api.common.HandType;

import java.util.Map;

public class TriggerTouchAction extends VRActionButton {
    public static final String MAINHAND_ID = "interactivemc_mtouch";
    public static final String OFFHAND_ID = "interactivemc_otouch";

    @Getter
    private final HandType hand;

    private TriggerPressAction pressAction;

    public TriggerTouchAction(@NotNull VRActionSet actionSet, @NotNull HandType hand) {
        super(
                actionSet,
                hand == HandType.MAIN ? MAINHAND_ID : OFFHAND_ID
        );
        this.hand = hand;
    }

    public void setPressAction(TriggerPressAction pressAction) {
        if (this.pressAction != null) {
            return;
        }
        this.pressAction = pressAction;
    }

    @Override
    protected void onPress() {
        if (!pressAction.isPressed()) {
            VisorDataProvider.INSTANCE.triggerStateUpdateListener.onTriggerStateUpdate(VisorConversions.handToBodyPart(hand), TriggerState.TOUCH);
        }
    }

    @Override
    protected void onRelease() {
        if (!pressAction.isPressed()) {
            VisorDataProvider.INSTANCE.triggerStateUpdateListener.onTriggerStateUpdate(VisorConversions.handToBodyPart(hand), TriggerState.RELEASE);
        }
    }

    @Override
    public @NotNull Map<VRInteractionProfileType, ActionBinding> getDefaultBindings() {
        return Map.of(
                VRInteractionProfileType.OCULUS_TOUCH, hand == HandType.MAIN ? new ActionBinding(OculusTouchProfile.BUTTON_TRIGGER_TOUCH_RIGHT, OculusTouchProfile.BUTTON_TRIGGER_TOUCH_LEFT) : new ActionBinding(OculusTouchProfile.BUTTON_TRIGGER_TOUCH_LEFT, OculusTouchProfile.BUTTON_TRIGGER_TOUCH_RIGHT),
                VRInteractionProfileType.VALVE_INDEX, hand == HandType.MAIN ? new ActionBinding(ValveIndexProfile.BUTTON_TRIGGER_TOUCH_RIGHT, ValveIndexProfile.BUTTON_TRIGGER_TOUCH_LEFT) : new ActionBinding(ValveIndexProfile.BUTTON_TRIGGER_TOUCH_LEFT, ValveIndexProfile.BUTTON_TRIGGER_TOUCH_RIGHT)
        );
    }

    @Override
    public @NotNull Component getName() {
        return hand == HandType.MAIN ? InteractiveMC.translation("key.mtouch") : InteractiveMC.translation("key.otouch");
    }
}
