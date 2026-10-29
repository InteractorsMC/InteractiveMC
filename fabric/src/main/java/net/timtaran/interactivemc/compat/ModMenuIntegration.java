package net.timtaran.interactivemc.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.midnightdust.lib.config.MidnightConfig;
import net.timtaran.interactivemc.init.InteractiveMC;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parentScreen -> MidnightConfig.getScreen(parentScreen, InteractiveMC.MOD_ID);
    }
}
