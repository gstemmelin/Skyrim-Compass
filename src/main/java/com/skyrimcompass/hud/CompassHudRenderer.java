package com.skyrimcompass.hud;

import com.skyrimcompass.config.CompassConfig;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointIcon;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;

/**
 * Renders the Skyrim-style horizontal compass bar and waypoint markers on the HUD
 * using Minecraft 26.2's {@link GuiGraphicsExtractor}.
 */
public final class CompassHudRenderer {

    private static final CardinalEntry[] CARDINALS = {
            new CardinalEntry(180.0f, "compass.skyrimcompass.dir.n", true),
            new CardinalEntry(-135.0f, "compass.skyrimcompass.dir.ne", false),
            new CardinalEntry(-90.0f, "compass.skyrimcompass.dir.e", true),
            new CardinalEntry(-45.0f, "compass.skyrimcompass.dir.se", false),
            new CardinalEntry(0.0f, "compass.skyrimcompass.dir.s", true),
            new CardinalEntry(45.0f, "compass.skyrimcompass.dir.sw", false),
            new CardinalEntry(90.0f, "compass.skyrimcompass.dir.w", true),
            new CardinalEntry(135.0f, "compass.skyrimcompass.dir.nw", false)
    };

    private CompassHudRenderer() {}

    public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        CompassConfig cfg = CompassConfig.get();
        if (!cfg.enabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return;
        }

        int screenWidth = graphics.guiWidth();
        int centerX = (screenWidth / 2) + cfg.offsetX;
        int topY = cfg.offsetY;

        int halfW = cfg.barWidth / 2;
        int barH = cfg.barHeight;
        float halfFov = cfg.compassFov / 2.0f;

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float playerYaw = Mth.wrapDegrees(client.player.getYRot(partialTick));

        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, topY);
        graphics.pose().scale(cfg.scale, cfg.scale);

        // Background and Skyrim-inspired top/bottom trim
        int bgColor = applyOpacity(cfg.backgroundColor, cfg.opacity);
        int borderColor = applyOpacity(cfg.borderColor, cfg.opacity);
        graphics.fill(-halfW, 0, halfW, barH, bgColor);
        graphics.fill(-halfW, 0, halfW, 1, borderColor);
        graphics.fill(-halfW, barH - 1, halfW, barH, borderColor);

        // Center focus needle
        graphics.fill(-1, 0, 1, 3, borderColor);
        graphics.fill(-1, barH - 3, 1, barH, borderColor);

        // enableScissor transforms coordinates by graphics.pose(), so use local bar coordinates.
        graphics.enableScissor(-halfW, -6, halfW, barH + 16);

        Font font = client.font;

        // Intermediate tick marks every 15 degrees
        for (int deg = -180; deg < 180; deg += 15) {
            float delta = Mth.wrapDegrees(deg - playerYaw);
            if (Math.abs(delta) > halfFov) {
                continue;
            }
            int x = Math.round((delta / halfFov) * halfW);
            float edgeFade = computeEdgeFade(Math.abs(delta), halfFov);
            int tickColor = applyOpacity(cfg.tickColor, cfg.opacity * edgeFade);
            boolean isMajor = (deg % 45 == 0);
            int tickH = isMajor ? 4 : 2;
            graphics.fill(x, 1, x + 1, 1 + tickH, tickColor);
        }

        // Cardinal and intercardinal labels
        for (CardinalEntry entry : CARDINALS) {
            float delta = Mth.wrapDegrees(entry.yaw - playerYaw);
            if (Math.abs(delta) > halfFov) {
                continue;
            }
            int x = Math.round((delta / halfFov) * halfW);
            float edgeFade = computeEdgeFade(Math.abs(delta), halfFov);
            int baseColor = "compass.skyrimcompass.dir.n".equals(entry.translationKey)
                    ? cfg.northColor
                    : cfg.cardinalColor;
            int textColor = applyOpacity(baseColor, cfg.opacity * edgeFade);

            String label = Component.translatable(entry.translationKey).getString();
            int labelW = font.width(label);
            int textY = (barH - font.lineHeight) / 2 + 1;
            graphics.text(font, label, x - labelW / 2, textY, textColor, true);
        }

        // Waypoints for current dimension
        String dimension = WaypointManager.getCurrentDimension(client);
        List<Waypoint> waypoints = WaypointManager.get().getVisibleForDimension(dimension);

        double px = client.player.getX();
        double py = client.player.getY();
        double pz = client.player.getZ();

        for (Waypoint wp : waypoints) {
            double dist = wp.distanceTo(px, py, pz);
            if (cfg.maxWaypointDistance > 0 && dist > cfg.maxWaypointDistance) {
                continue;
            }

            double dx = wp.x - px;
            double dz = wp.z - pz;
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float delta = Mth.wrapDegrees(targetYaw - playerYaw);

            // Clamp slightly to edges if within 110% of halfFov for smooth fade-out
            if (Math.abs(delta) > halfFov) {
                continue;
            }

            int x = Math.round((delta / halfFov) * halfW);
            float edgeFade = computeEdgeFade(Math.abs(delta), halfFov);
            float focusAttenuation = 1.0f - 0.35f * (Math.abs(delta) / halfFov);
            float distAttenuation = computeDistanceAttenuation(dist, cfg.maxWaypointDistance);

            float combinedAlpha = cfg.opacity * edgeFade * focusAttenuation * distAttenuation;
            if (combinedAlpha < 0.05f) {
                continue;
            }

            float iconScale = Mth.clamp(focusAttenuation * (0.7f + 0.3f * distAttenuation), 0.55f, 1.0f);
            int wpColor = applyOpacity(wp.color, combinedAlpha);
            int iconCenterY = barH / 2;

            drawWaypointIcon(graphics, x, iconCenterY, wp.icon, cfg.iconStyle, wpColor, iconScale);

            if (cfg.showDistances) {
                String distText = formatDistance(dist);
                int distW = font.width(distText);
                int distColor = applyOpacity(0xFFFFFFFF, combinedAlpha);
                graphics.text(font, distText, x - distW / 2, barH + 2, distColor, true);
            }
        }

        graphics.disableScissor();
        graphics.pose().popMatrix();
    }

    private static void drawWaypointIcon(GuiGraphicsExtractor graphics, int cx, int cy,
                                         WaypointIcon icon, CompassConfig.IconStyle style,
                                         int color, float iconScale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(cx, cy);
        graphics.pose().scale(iconScale, iconScale);

        int outline = applyOpacity(0xFF000000, ((color >>> 24) & 0xFF) / 255.0f);

        switch (style) {
            case MINIMAL_DOT -> {
                graphics.fill(-3, -3, 3, 3, outline);
                graphics.fill(-2, -2, 2, 2, color);
            }
            case CLASSIC_PIN -> {
                graphics.fill(-3, -5, 3, 1, outline);
                graphics.fill(-2, -4, 2, 0, color);
                graphics.fill(-1, 1, 1, 4, color);
            }
            case SKYRIM_DIAMOND -> drawIconShape(graphics, icon, color, outline);
        }

        graphics.pose().popMatrix();
    }

    private static void drawIconShape(GuiGraphicsExtractor graphics, WaypointIcon icon, int color, int outline) {
        switch (icon) {
            case HOME -> {
                // Roof + house body
                graphics.fill(-4, -1, 4, 4, outline);
                graphics.fill(-3, 0, 3, 3, color);
                graphics.fill(-4, -2, 4, 0, color);
                graphics.fill(-2, -4, 2, -2, color);
            }
            case SKULL -> {
                // Death skull silhouette
                graphics.fill(-4, -4, 4, 2, outline);
                graphics.fill(-3, -3, 3, 1, color);
                graphics.fill(-2, 1, 2, 4, color);
                graphics.fill(-2, -2, -1, -1, outline);
                graphics.fill(1, -2, 2, -1, outline);
            }
            case PORTAL -> {
                // Hollow portal frame
                graphics.fill(-4, -4, 4, 4, color);
                graphics.fill(-2, -2, 2, 2, outline);
            }
            case FLAG -> {
                // Pole + flag
                graphics.fill(-3, -4, -2, 4, color);
                graphics.fill(-2, -4, 4, 0, color);
            }
            case STAR -> {
                // 4-point star
                graphics.fill(-1, -5, 1, 5, color);
                graphics.fill(-5, -1, 5, 1, color);
                graphics.fill(-2, -2, 2, 2, color);
            }
            default -> {
                // Classic Skyrim diamond marker (DIAMOND, MINE, VILLAGE)
                graphics.fill(-4, -1, 4, 1, outline);
                graphics.fill(-1, -4, 1, 4, outline);
                graphics.fill(-3, -2, 3, 2, color);
                graphics.fill(-2, -3, 2, 3, color);
                graphics.fill(-4, 0, 4, 1, color);
                graphics.fill(0, -4, 1, 4, color);
            }
        }
    }

    private static float computeEdgeFade(float absDelta, float halfFov) {
        float fadeStart = halfFov * 0.78f;
        if (absDelta <= fadeStart) {
            return 1.0f;
        }
        return Mth.clamp(1.0f - (absDelta - fadeStart) / (halfFov - fadeStart), 0.0f, 1.0f);
    }

    private static float computeDistanceAttenuation(double dist, int maxDist) {
        if (maxDist <= 0) {
            return Mth.clamp(1.0f - (float) (dist / 4000.0) * 0.45f, 0.55f, 1.0f);
        }
        float ratio = (float) (dist / maxDist);
        return Mth.clamp(1.0f - ratio * 0.6f, 0.4f, 1.0f);
    }

    private static String formatDistance(double dist) {
        if (dist >= 1000.0) {
            return String.format("%.1fkm", dist / 1000.0);
        }
        return Math.round(dist) + "m";
    }

    private static int applyOpacity(int argb, float opacity) {
        int a = (argb >>> 24) & 0xFF;
        int newA = Mth.clamp(Math.round(a * Mth.clamp(opacity, 0.0f, 1.0f)), 0, 255);
        return (newA << 24) | (argb & 0x00FFFFFF);
    }

    private record CardinalEntry(float yaw, String translationKey, boolean major) {}
}
