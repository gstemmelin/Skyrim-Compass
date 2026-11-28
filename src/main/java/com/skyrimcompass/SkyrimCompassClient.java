package com.skyrimcompass;

import com.skyrimcompass.config.CompassConfig;
import com.skyrimcompass.hud.CompassHudRenderer;
import com.skyrimcompass.input.KeyMappings;
import com.skyrimcompass.waypoints.WaypointManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side entrypoint for the Skyrim Compass mod.
 * Initializes configuration, waypoint storage, key mappings, and the HUD renderer.
 */
public class SkyrimCompassClient implements ClientModInitializer {
    public static final String MOD_ID = "skyrimcompass";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Identifier COMPASS_HUD_ID = Identifier.fromNamespaceAndPath(MOD_ID, "compass_hud");

    @Override
    public void onInitializeClient() {
        CompassConfig.load();
        KeyMappings.register();

        // Register HUD element before vanilla chat so chat overlays cleanly when open.
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                COMPASS_HUD_ID,
                CompassHudRenderer::extract
        );

        // Load/save world-specific waypoints on join/disconnect.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                WaypointManager.get().onWorldJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                WaypointManager.get().onWorldLeave());

        LOGGER.info("Skyrim Compass initialized for Minecraft 26.2");
    }
}
