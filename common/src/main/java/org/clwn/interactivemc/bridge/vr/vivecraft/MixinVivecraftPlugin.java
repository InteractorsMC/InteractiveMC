/*
 * This file is part of InteractiveMC.
 * Licensed under LGPL 3.0.
 */
package org.clwn.interactivemc.bridge.vr.vivecraft;

import org.clwn.interactivemc.bridge.MixinCompatPlugin;

public class MixinVivecraftPlugin extends MixinCompatPlugin {
    @Override
    public String getModId() {
        return "vivecraft";
    }
}
