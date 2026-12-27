package com.skyrimcompass.fabric;

import com.skyrimcompass.config.CompassConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Fabric Mod Menu integration delegating to the shared YACL config screen.
 */
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CompassConfigScreen::createConfigScreen;
    }
}
