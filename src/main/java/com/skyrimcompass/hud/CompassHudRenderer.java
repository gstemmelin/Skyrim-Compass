package com.skyrimcompass.hud;

import com.skyrimcompass.SkyrimCompassClient;
import com.skyrimcompass.config.CompassConfig;
import com.skyrimcompass.waypoints.IconTextureCache;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointIcon;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.List;

/**
 * Renders the Skyrim-style horizontal compass bar and waypoint markers on the HUD
 * using Minecraft 26.2's {@link GuiGraphicsExtractor}.
 */
public final class CompassHudRenderer {

    private static final double ELEVATION_THRESHOLD = 5.0;

    private static final Identifier ARROW_UP_TEX = Identifier.fromNamespaceAndPath(
            SkyrimCompassClient.MOD_ID, "textures/gui/icons/arrow_up.png"
    );
    private static final Identifier ARROW_DOWN_TEX = Identifier.fromNamespaceAndPath(
            SkyrimCompassClient.MOD_ID, "textures/gui/icons/arrow_down.png"
    );

    private static final CardinalEntry[] CARDINALS = {
            new CardinalEntry(180.0f, "compass.skyrimcompass.dir.n"),
            new CardinalEntry(-135.0f, "compass.skyrimcompass.dir.ne"),
            new CardinalEntry(-90.0f, "compass.skyrimcompass.dir.e"),
            new CardinalEntry(-45.0f, "compass.skyrimcompass.dir.se"),
            new CardinalEntry(0.0f, "compass.skyrimcompass.dir.s"),
            new CardinalEntry(45.0f, "compass.skyrimcompass.dir.sw"),
            new CardinalEntry(90.0f, "compass.skyrimcompass.dir.w"),
            new CardinalEntry(135.0f, "compass.skyrimcompass.dir.nw")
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

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        float playerYaw = Mth.wrapDegrees(client.player.getYRot(partialTick));

        renderCompass(
                graphics,
                client.font,
                playerYaw,
                client.player.getX(),
                client.player.getY(),
                client.player.getZ(),
                WaypointManager.get().getVisibleForDimension(WaypointManager.getCurrentDimension(client))
        );
    }

    /**
     * Renders the compass at its configured position and scale.
     * Shared between the live HUD and the interactive HUD layout editor.
     */
    public static void renderCompass(GuiGraphicsExtractor graphics, Font font, float playerYaw,
                                     double px, double py, double pz, List<Waypoint> waypoints) {
        CompassConfig cfg = CompassConfig.get();
        int screenWidth = graphics.guiWidth();
        int centerX = (screenWidth / 2) + cfg.offsetX;
        int topY = cfg.offsetY;

        int halfW = cfg.barWidth / 2;
        int barH = cfg.barHeight;
        float halfFov = cfg.compassFov / 2.0f;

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
        graphics.enableScissor(-halfW, -14, halfW, barH + 18);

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

        // Waypoints
        for (Waypoint wp : waypoints) {
            double dist = wp.distanceTo(px, py, pz);
            if (cfg.maxWaypointDistance > 0 && dist > cfg.maxWaypointDistance) {
                continue;
            }

            double dx = wp.x - px;
            double dz = wp.z - pz;
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float delta = Mth.wrapDegrees(targetYaw - playerYaw);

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

            float iconScale = Mth.clamp(focusAttenuation * (0.75f + 0.25f * distAttenuation), 0.65f, 1.0f);
            int wpColor = applyOpacity(wp.color, combinedAlpha);
            int fullAlphaWhite = applyOpacity(0xFFFFFFFF, combinedAlpha);
            int iconCenterY = barH / 2;
            double dy = wp.y - py;

            drawWaypointIcon(graphics, x, iconCenterY, wp.icon, cfg.iconStyle, wpColor, fullAlphaWhite, iconScale, dy);

            if (cfg.showDistances) {
                String distText = formatDistance(dist);
                int distW = font.width(distText);
                graphics.text(font, distText, x - distW / 2, barH + 3, wpColor, true);
            }
        }

        graphics.disableScissor();
        graphics.pose().popMatrix();
    }

    private static void drawWaypointIcon(GuiGraphicsExtractor graphics, int cx, int cy,
                                         WaypointIcon icon, CompassConfig.IconStyle style,
                                         int wpColor, int fullAlphaWhite, float iconScale, double dy) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(cx, cy);
        graphics.pose().scale(iconScale, iconScale);

        int outline = applyOpacity(0xFF000000, ((wpColor >>> 24) & 0xFF) / 255.0f);

        switch (style) {
            case MINIMAL_DOT -> {
                graphics.fill(-3, -3, 3, 3, outline);
                graphics.fill(-2, -2, 2, 2, wpColor);
            }
            case CLASSIC_PIN -> {
                graphics.fill(-3, -5, 3, 1, outline);
                graphics.fill(-2, -4, 2, 0, wpColor);
                graphics.fill(-1, 1, 1, 4, wpColor);
            }
            case SKYRIM_DIAMOND -> {
                Identifier tex = IconTextureCache.getTintedTexture(icon, wpColor);
                int size = IconTextureCache.getIconSize(icon);
                int half = size / 2;
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        tex,
                        -half, -half,
                        0.0f, 0.0f,
                        size, size,
                        size, size,
                        fullAlphaWhite
                );
            }
        }

        // Elevation indicator arrow (up or down)
        if (dy > ELEVATION_THRESHOLD) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    ARROW_UP_TEX,
                    -5, -13,
                    0.0f, 0.0f,
                    10, 6,
                    10, 6,
                    fullAlphaWhite
            );
        } else if (dy < -ELEVATION_THRESHOLD) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    ARROW_DOWN_TEX,
                    -5, 7,
                    0.0f, 0.0f,
                    10, 6,
                    10, 6,
                    fullAlphaWhite
            );
        }

        graphics.pose().popMatrix();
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

    private record CardinalEntry(float yaw, String translationKey) {}
}
