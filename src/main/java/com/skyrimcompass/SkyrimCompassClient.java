package com.skyrimcompass;

import com.skyrimcompass.config.CompassConfig;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared loader-agnostic constants and initialization for Skyrim Compass.
 */
public final class SkyrimCompassClient {
    public static final String MOD_ID = "skyrimcompass";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Identifier COMPASS_HUD_ID = Identifier.fromNamespaceAndPath(MOD_ID, "compass_hud");

    private SkyrimCompassClient() {}

    public static void init() {
        CompassConfig.load();
    }
}
