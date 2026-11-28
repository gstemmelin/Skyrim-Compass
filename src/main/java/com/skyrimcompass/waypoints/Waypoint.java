package com.skyrimcompass.waypoints;

import java.util.UUID;

/**
 * Represents a saved waypoint in a specific world and dimension.
 */
public class Waypoint {
    public String id;
    public String name;
    public double x;
    public double y;
    public double z;
    public String dimension;
    public int color;
    public WaypointIcon icon;
    public boolean visible;
    public boolean deathPoint;
    public long createdAt;

    public Waypoint() {
        this.id = UUID.randomUUID().toString();
        this.name = "Waypoint";
        this.dimension = "minecraft:overworld";
        this.color = 0xFFFFD700;
        this.icon = WaypointIcon.DIAMOND;
        this.visible = true;
        this.deathPoint = false;
        this.createdAt = System.currentTimeMillis();
    }

    public Waypoint(String name, double x, double y, double z, String dimension,
                    int color, WaypointIcon icon, boolean visible, boolean deathPoint) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.color = color;
        this.icon = icon != null ? icon : WaypointIcon.DIAMOND;
        this.visible = visible;
        this.deathPoint = deathPoint;
        this.createdAt = System.currentTimeMillis();
    }

    public double distanceTo(double px, double py, double pz) {
        double dx = this.x - px;
        double dy = this.y - py;
        double dz = this.z - pz;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public double horizontalDistanceTo(double px, double pz) {
        double dx = this.x - px;
        double dz = this.z - pz;
        return Math.sqrt(dx * dx + dz * dz);
    }
}
