package com.skyrimcompass.waypoints;

import net.minecraft.network.chat.Component;

/**
 * Available waypoint marker icons.
 */
public enum WaypointIcon {
    DIAMOND("icon.skyrimcompass.diamond"),
    HOME("icon.skyrimcompass.home"),
    MINE("icon.skyrimcompass.mine"),
    VILLAGE("icon.skyrimcompass.village"),
    PORTAL("icon.skyrimcompass.portal"),
    SKULL("icon.skyrimcompass.skull"),
    STAR("icon.skyrimcompass.star"),
    FLAG("icon.skyrimcompass.flag");

    private final String translationKey;

    WaypointIcon(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public WaypointIcon next() {
        WaypointIcon[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
