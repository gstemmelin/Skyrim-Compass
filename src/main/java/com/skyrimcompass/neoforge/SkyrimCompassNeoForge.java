package com.skyrimcompass.neoforge;

import com.skyrimcompass.SkyrimCompassClient;
import com.skyrimcompass.config.CompassConfigScreen;
import com.skyrimcompass.hud.CompassHudRenderer;
import com.skyrimcompass.input.KeyMappings;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NeoForge client entrypoint for Skyrim Compass.
 */
@Mod(value = SkyrimCompassClient.MOD_ID, dist = Dist.CLIENT)
public class SkyrimCompassNeoForge {

    public SkyrimCompassNeoForge(IEventBus modBus, ModContainer container) {
        SkyrimCompassClient.init();

        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (client, parent) -> CompassConfigScreen.createConfigScreen(parent)
        );

        modBus.addListener(this::onRegisterKeyMappings);
        modBus.addListener(this::onRegisterGuiLayers);

        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogout);

        SkyrimCompassClient.LOGGER.info("Skyrim Compass initialized (NeoForge 26.2)");
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(KeyMappings.CATEGORY);
        KeyMappings.register(mapping -> {
            event.register(mapping);
            return mapping;
        });
    }

    private void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerBelow(
                VanillaGuiLayers.CHAT,
                SkyrimCompassClient.COMPASS_HUD_ID,
                CompassHudRenderer::extract
        );
    }

    private void onClientTick(ClientTickEvent.Post event) {
        KeyMappings.handleClientTick(Minecraft.getInstance());
    }

    private void onPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        WaypointManager.get().onWorldJoin(Minecraft.getInstance());
    }

    private void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        WaypointManager.get().onWorldLeave();
    }
}
