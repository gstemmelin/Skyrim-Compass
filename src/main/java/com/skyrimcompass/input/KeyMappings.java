package com.skyrimcompass.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.skyrimcompass.SkyrimCompassClient;
import com.skyrimcompass.config.CompassConfig;
import com.skyrimcompass.gui.CompassLayoutScreen;
import com.skyrimcompass.gui.WaypointEditScreen;
import com.skyrimcompass.gui.WaypointListScreen;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Registers client key mappings and handles per-tick input and death checks.
 */
public final class KeyMappings {

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(SkyrimCompassClient.MOD_ID, "category")
    );

    public static KeyMapping quickWaypointKey;
    public static KeyMapping createWaypointMenuKey;
    public static KeyMapping openWaypointsKey;
    public static KeyMapping toggleCompassKey;
    public static KeyMapping editLayoutKey;

    private KeyMappings() {}

    public static void register() {
        quickWaypointKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyrimcompass.quick_waypoint",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                CATEGORY
        ));

        createWaypointMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyrimcompass.create_waypoint_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                CATEGORY
        ));

        openWaypointsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyrimcompass.open_waypoints",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                CATEGORY
        ));

        toggleCompassKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyrimcompass.toggle_compass",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                CATEGORY
        ));

        editLayoutKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyrimcompass.edit_layout",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WaypointManager.get().tickDeathCheck(client);

            while (quickWaypointKey.consumeClick()) {
                if (client.player != null) {
                    int bx = (int) Math.floor(client.player.getX());
                    int by = (int) Math.floor(client.player.getY());
                    int bz = (int) Math.floor(client.player.getZ());
                    String defaultName = Component.translatable("waypoint.skyrimcompass.quick_name", bx, by, bz).getString();
                    Waypoint created = WaypointManager.get().createQuickWaypoint(client, defaultName);
                    if (created != null) {
                        client.player.sendOverlayMessage(
                                Component.translatable("message.skyrimcompass.waypoint_created", created.name)
                        );
                    }
                }
            }

            while (createWaypointMenuKey.consumeClick()) {
                if (client.player != null) {
                    client.setScreenAndShow(new WaypointEditScreen(null, null));
                }
            }

            while (openWaypointsKey.consumeClick()) {
                if (client.player != null) {
                    client.setScreenAndShow(new WaypointListScreen(null));
                }
            }

            while (toggleCompassKey.consumeClick()) {
                CompassConfig cfg = CompassConfig.get();
                cfg.enabled = !cfg.enabled;
                CompassConfig.save();
                if (client.player != null) {
                    client.player.sendOverlayMessage(
                            Component.translatable(cfg.enabled
                                    ? "message.skyrimcompass.compass_enabled"
                                    : "message.skyrimcompass.compass_disabled")
                    );
                }
            }

            while (editLayoutKey.consumeClick()) {
                if (client.player != null) {
                    client.setScreenAndShow(new CompassLayoutScreen(null));
                }
            }
        });
    }
}
