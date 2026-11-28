package com.skyrimcompass.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.skyrimcompass.SkyrimCompassClient;
import net.fabricmc.loader.api.FabricLoader;

import java.awt.Color;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistent client configuration for Skyrim Compass.
 * Changes are applied immediately in memory and saved as JSON.
 */
public class CompassConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("skyrimcompass.json");

    private static CompassConfig instance = new CompassConfig();

    // General
    public boolean enabled = true;
    public boolean autoDeathWaypoint = true;

    // Layout & Dimensions
    public int offsetX = 0;
    public int offsetY = 12;
    public int barWidth = 260;
    public int barHeight = 20;
    public float scale = 1.0f;
    public float opacity = 0.85f;
    public int compassFov = 180;

    // Waypoints & Icons
    public boolean showDistances = true;
    public int maxWaypointDistance = 2500; // 0 = unlimited
    public IconStyle iconStyle = IconStyle.SKYRIM_DIAMOND;

    // Colors (ARGB)
    public int backgroundColor = 0x90101216;
    public int borderColor = 0xCC9A8B6E;
    public int tickColor = 0xFFD0C4A8;
    public int cardinalColor = 0xFFF2E6C9;
    public int northColor = 0xFFFF5555;

    public enum IconStyle {
        SKYRIM_DIAMOND,
        CLASSIC_PIN,
        MINIMAL_DOT
    }

    public static CompassConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                CompassConfig loaded = GSON.fromJson(reader, CompassConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                SkyrimCompassClient.LOGGER.error("Failed to load Skyrim Compass config, using defaults.", e);
                instance = new CompassConfig();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            SkyrimCompassClient.LOGGER.error("Failed to save Skyrim Compass config.", e);
        }
    }

    /**
     * Converts an ARGB integer to {@link java.awt.Color} for YACL's ColorController.
     */
    public static Color toAwtColor(int argb) {
        return new Color(argb, true);
    }

    /**
     * Converts a {@link java.awt.Color} back to an ARGB integer.
     */
    public static int toArgb(Color color) {
        return color.getRGB();
    }
}
