package com.skyrimcompass.fabric;

import com.skyrimcompass.SkyrimCompassClient;
import com.skyrimcompass.hud.CompassHudRenderer;
import com.skyrimcompass.input.KeyMappings;
import com.skyrimcompass.waypoints.WaypointManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

/**
 * Fabric client entrypoint for Skyrim Compass.
 */
public class SkyrimCompassFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        SkyrimCompassClient.init();

        KeyMappings.register(KeyMappingHelper::registerKeyMapping);
        ClientTickEvents.END_CLIENT_TICK.register(KeyMappings::handleClientTick);

        // Register HUD element before vanilla chat so chat overlays cleanly when open.
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                SkyrimCompassClient.COMPASS_HUD_ID,
                CompassHudRenderer::extract
        );

        // Load/save world-specific waypoints on join/disconnect.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                WaypointManager.get().onWorldJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                WaypointManager.get().onWorldLeave());

        SkyrimCompassClient.LOGGER.info("Skyrim Compass initialized (Fabric 26.2)");
    }
}
