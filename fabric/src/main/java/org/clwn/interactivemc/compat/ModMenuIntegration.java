package org.clwn.interactivemc.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.midnightdust.lib.config.MidnightConfig;
import org.clwn.interactivemc.core.InteractiveMC;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parentScreen -> MidnightConfig.getScreen(parentScreen, InteractiveMC.MOD_ID);
    }
}
