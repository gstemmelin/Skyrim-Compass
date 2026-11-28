package com.skyrimcompass.waypoints;

import com.skyrimcompass.SkyrimCompassClient;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;

/**
 * Available waypoint marker icons with associated 16x16 HUD textures.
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
    private final Identifier texture;

    WaypointIcon(String translationKey) {
        this.translationKey = translationKey;
        this.texture = Identifier.fromNamespaceAndPath(
                SkyrimCompassClient.MOD_ID,
                "textures/gui/icons/" + name().toLowerCase(Locale.ROOT) + ".png"
        );
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public Identifier getTexture() {
        return texture;
    }

    public WaypointIcon next() {
        WaypointIcon[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
