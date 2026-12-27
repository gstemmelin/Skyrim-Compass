package com.skyrimcompass.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.skyrimcompass.SkyrimCompassClient;
import com.skyrimcompass.config.CompassConfig;
import com.skyrimcompass.gui.CompassLayoutScreen;
import com.skyrimcompass.gui.WaypointEditScreen;
import com.skyrimcompass.gui.WaypointListScreen;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.function.UnaryOperator;

/**
 * Defines client key mappings and handles per-tick input and death checks.
 * Loader entrypoints call {@link #register(UnaryOperator)} and {@link #handleClientTick(Minecraft)}.
 */
public final class KeyMappings {

    //? if fabric {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(SkyrimCompassClient.MOD_ID, "category")
    );
    //?} else {
    /*public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(SkyrimCompassClient.MOD_ID, "category")
    );
    *///?}

    public static KeyMapping quickWaypointKey;
    public static KeyMapping createWaypointMenuKey;
    public static KeyMapping openWaypointsKey;
    public static KeyMapping toggleCompassKey;
    public static KeyMapping editLayoutKey;

    private KeyMappings() {}

    public static void register(UnaryOperator<KeyMapping> registrar) {
        quickWaypointKey = registrar.apply(new KeyMapping(
                "key.skyrimcompass.quick_waypoint",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                CATEGORY
        ));

        createWaypointMenuKey = registrar.apply(new KeyMapping(
                "key.skyrimcompass.create_waypoint_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                CATEGORY
        ));

        openWaypointsKey = registrar.apply(new KeyMapping(
                "key.skyrimcompass.open_waypoints",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                CATEGORY
        ));

        toggleCompassKey = registrar.apply(new KeyMapping(
                "key.skyrimcompass.toggle_compass",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                CATEGORY
        ));

        editLayoutKey = registrar.apply(new KeyMapping(
                "key.skyrimcompass.edit_layout",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY
        ));
    }

    public static void handleClientTick(Minecraft client) {
        WaypointManager.get().tickDeathCheck(client);

        if (quickWaypointKey == null) {
            return;
        }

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
    }
}
