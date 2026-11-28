package com.skyrimcompass.waypoints;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.skyrimcompass.SkyrimCompassClient;
import com.skyrimcompass.config.CompassConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Manages waypoints per world/server and dimension, with JSON persistence
 * and automatic death waypoint creation.
 */
public class WaypointManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<Waypoint>>() {}.getType();
    private static final Path WAYPOINTS_DIR = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("skyrimcompass")
            .resolve("waypoints");

    private static final WaypointManager INSTANCE = new WaypointManager();

    private final List<Waypoint> waypoints = new ArrayList<>();
    private String currentWorldId = null;
    private boolean wasDead = false;

    private WaypointManager() {}

    public static WaypointManager get() {
        return INSTANCE;
    }

    public synchronized void onWorldJoin(Minecraft client) {
        this.currentWorldId = resolveWorldId(client);
        this.wasDead = false;
        load();
    }

    public synchronized void onWorldLeave() {
        if (this.currentWorldId != null) {
            save();
        }
        this.waypoints.clear();
        this.currentWorldId = null;
        this.wasDead = false;
    }

    public synchronized List<Waypoint> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(waypoints));
    }

    public synchronized List<Waypoint> getVisibleForDimension(String dimension) {
        List<Waypoint> result = new ArrayList<>();
        for (Waypoint wp : waypoints) {
            if (wp.visible && wp.dimension != null && wp.dimension.equals(dimension)) {
                result.add(wp);
            }
        }
        return result;
    }

    public synchronized void add(Waypoint waypoint) {
        waypoints.add(waypoint);
        save();
    }

    public synchronized void update(Waypoint updated) {
        for (int i = 0; i < waypoints.size(); i++) {
            if (waypoints.get(i).id.equals(updated.id)) {
                waypoints.set(i, updated);
                save();
                return;
            }
        }
    }

    public synchronized void remove(String id) {
        if (waypoints.removeIf(wp -> wp.id.equals(id))) {
            save();
        }
    }

    public synchronized void toggleVisibility(String id) {
        for (Waypoint wp : waypoints) {
            if (wp.id.equals(id)) {
                wp.visible = !wp.visible;
                save();
                return;
            }
        }
    }

    public Waypoint createQuickWaypoint(Minecraft client, String name) {
        if (client.player == null || client.level == null) {
            return null;
        }
        String dim = getCurrentDimension(client);
        double x = Math.round(client.player.getX() * 10.0) / 10.0;
        double y = Math.round(client.player.getY() * 10.0) / 10.0;
        double z = Math.round(client.player.getZ() * 10.0) / 10.0;

        Waypoint wp = new Waypoint(name, x, y, z, dim, 0xFFFFD700, WaypointIcon.DIAMOND, true, false);
        add(wp);
        return wp;
    }

    /**
     * Polled every client tick to detect player death and create an automatic death waypoint.
     */
    public void tickDeathCheck(Minecraft client) {
        if (client.player == null || client.level == null) {
            wasDead = false;
            return;
        }

        boolean isDead = client.player.isDeadOrDying() || client.player.getHealth() <= 0.0f;
        if (isDead && !wasDead) {
            wasDead = true;
            if (CompassConfig.get().autoDeathWaypoint) {
                int bx = (int) Math.floor(client.player.getX());
                int by = (int) Math.floor(client.player.getY());
                int bz = (int) Math.floor(client.player.getZ());
                String name = Component.translatable("waypoint.skyrimcompass.death_name", bx, by, bz).getString();
                String dim = getCurrentDimension(client);

                Waypoint deathWp = new Waypoint(
                        name,
                        client.player.getX(),
                        client.player.getY(),
                        client.player.getZ(),
                        dim,
                        0xFFFF4444,
                        WaypointIcon.SKULL,
                        true,
                        true
                );
                add(deathWp);
            }
        } else if (!isDead && client.player.isAlive() && client.player.getHealth() > 0.0f) {
            wasDead = false;
        }
    }

    public static String getCurrentDimension(Minecraft client) {
        if (client.level != null) {
            return client.level.dimension().identifier().toString();
        }
        return "minecraft:overworld";
    }

    private static String resolveWorldId(Minecraft client) {
        if (client.getSingleplayerServer() != null) {
            String folderName = client.getSingleplayerServer()
                    .getWorldPath(LevelResource.ROOT)
                    .getParent()
                    .getFileName()
                    .toString();
            return "sp_" + sanitizeFileName(folderName);
        }
        if (client.getCurrentServer() != null) {
            return "mp_" + sanitizeFileName(client.getCurrentServer().ip);
        }
        return "default";
    }

    private static String sanitizeFileName(String raw) {
        return raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
    }

    private Path getWorldFilePath() {
        String id = currentWorldId != null ? currentWorldId : "default";
        return WAYPOINTS_DIR.resolve(id + ".json");
    }

    private void load() {
        waypoints.clear();
        Path file = getWorldFilePath();
        if (!Files.exists(file)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            List<Waypoint> loaded = GSON.fromJson(reader, LIST_TYPE);
            if (loaded != null) {
                waypoints.addAll(loaded);
            }
        } catch (Exception e) {
            SkyrimCompassClient.LOGGER.error("Failed to load waypoints from {}", file, e);
        }
    }

    private void save() {
        if (currentWorldId == null) {
            return;
        }
        Path file = getWorldFilePath();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(waypoints, LIST_TYPE, writer);
            }
        } catch (IOException e) {
            SkyrimCompassClient.LOGGER.error("Failed to save waypoints to {}", file, e);
        }
    }
}
