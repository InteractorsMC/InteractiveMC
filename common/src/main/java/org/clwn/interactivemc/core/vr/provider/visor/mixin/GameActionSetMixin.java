/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */

package org.clwn.interactivemc.core.vr.provider.visor.mixin;

import org.clwn.interactivemc.core.vr.provider.visor.GripAction;
import org.clwn.interactivemc.core.vr.provider.visor.TriggerPressAction;
import org.clwn.interactivemc.core.vr.provider.visor.TriggerTouchAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.vmstudio.visor.api.client.input.action.VRAction;
import org.vmstudio.visor.api.common.HandType;
import org.vmstudio.visor.core.client.input.actions.ActionLeftMouse;
import org.vmstudio.visor.core.client.input.actions.game.GameActionHotBar;
import org.vmstudio.visor.core.client.input.actionset.GameActionSet;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = GameActionSet.class, remap = false)
public class GameActionSetMixin {
    @Inject(method = "loadActions", at = @At("RETURN"), cancellable = true)
    protected void interactivemc$injectActions(CallbackInfoReturnable<List<VRAction>> cir) {
        List<VRAction> actions = new ArrayList<>();
        GameActionSet gameActionSet = (GameActionSet) (Object) this;

        for (VRAction action : cir.getReturnValue()) {
            // todo: I'm waiting for you, Phoenix
            if (action instanceof GameActionHotBar gameActionHotBar) {
                HandType handType = gameActionHotBar.getId().contains("main") ? HandType.MAIN : HandType.OFFHAND;

                actions.add(new GripAction(gameActionSet, handType, gameActionHotBar));
            } else if (action instanceof ActionLeftMouse leftMouse) {
                HandType handType = leftMouse.getId().contains("main") ? HandType.MAIN : HandType.OFFHAND;

                TriggerTouchAction triggerTouchAction = new TriggerTouchAction(gameActionSet, handType);
                TriggerPressAction triggerPressAction = new TriggerPressAction(gameActionSet, handType, triggerTouchAction, leftMouse);
                triggerTouchAction.setPressAction(triggerPressAction);

                actions.add(triggerTouchAction);
                actions.add(triggerPressAction);
            }  else {
                actions.add(action);
            }
        }

        cir.setReturnValue(actions);
    }
}
