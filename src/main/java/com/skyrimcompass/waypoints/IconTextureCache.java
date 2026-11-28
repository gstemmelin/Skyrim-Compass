package com.skyrimcompass.waypoints;

import com.mojang.blaze3d.platform.NativeImage;
import com.skyrimcompass.SkyrimCompassClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Generates and caches runtime-tinted waypoint icon textures.
 * <ul>
 *   <li>{@link WaypointIcon#FLAG} uses the original 14x14 sprite as a runtime tint mask,
 *   recoloring ONLY the 3 red cloth tones while keeping wood pole, outline, and alpha identical.</li>
 *   <li>All other icons are generated from deterministic 16x16 character matrices where only
 *   {@code T}, {@code L} (+30% brightness), and {@code D} (-30% brightness) take the waypoint color.</li>
 * </ul>
 */
public final class IconTextureCache {

    // Fixed palette colors for 16x16 matrices
    private static final int COL_OUTLINE = 0xFF15121E;
    private static final int COL_WHITE   = 0xFFFFFFFF;
    private static final int COL_WOOD    = 0xFF9C6B30;
    private static final int COL_GRAY    = 0xFF8A92A8;

    // Original red cloth tones in flag_original.png (ARGB)
    private static final int FLAG_ORIG_BASE   = 0xFFB84A39;
    private static final int FLAG_ORIG_LIGHT  = 0xFFE07B53;
    private static final int FLAG_ORIG_SHADOW = 0xFF6E2C26;

    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private static final String[] DIAMOND_MATRIX = {
            ".......OO.......",
            "......OLLO......",
            ".....OLLTTO.....",
            "....OLLTTDDO....",
            "...OLLTWWTDDO...",
            "..OLLTWWWWTDDO..",
            ".OLLTWT..TWTDDO.",
            "OLLTDT....TDTDDO",
            "OTTTDT....TDTDDO",
            ".OTTDT....TDTDO.",
            "..OTTDWWWWTDDO..",
            "...OTTDWWTDDO...",
            "....OTTTDDDO....",
            ".....OTTDDO.....",
            "......ODDO......",
            ".......OO......."
    };

    private static final String[] HOME_MATRIX = {
            ".......OO.......",
            "......OLLO......",
            ".....OLLTTO.....",
            "....OLLTTTDO....",
            "...OLLTTTTDDO...",
            "..OLLTTTTTTDDO..",
            ".OLLTTTTTTTTDDO.",
            "OLLTTTTTTDDDDDDO",
            ".OOWWWWWWWWWWOO.",
            "..OWWWGGGGWWWO..",
            "..OWWGGBBGGWWO..",
            "..OWWGGBBGGWWO..",
            "..OWWGGBBGGWWO..",
            "..OGGGGBBGGGGO..",
            "..OOOOOOOOOOOO..",
            "................"
    };

    private static final String[] MINE_MATRIX = {
            "....OOOOOOOO....",
            "...OLLLLTTTDO...",
            "..OLLOOOOOTDDO..",
            "..OLO....OOTDDO.",
            "..........OOTDO.",
            ".........OBOTDO.",
            "........OBO.ODO.",
            ".......OBO...OO.",
            "......OBO.......",
            ".....OBO........",
            "....OBO.........",
            "...OBO..........",
            "..OBO...........",
            ".OBO............",
            ".OO.............",
            "................"
    };

    private static final String[] VILLAGE_MATRIX = {
            "..OO........OO..",
            ".OLLO......OTTO.",
            "OLLTTO....OTTDO.",
            "OLTTDO....OTDDO.",
            "OGGGGGO..OGGGGGO",
            "OGWGGGO..OGWGGGO",
            "OGGGGGOOOOGGGGGO",
            "OGGGGGLLTTGGGGGO",
            "OGGGGGTTTTGGGGGO",
            "OGGBBGGGGGGGBBGO",
            "OGGBBGGGGGGGBBGO",
            "OGGBBGGGGGGGBBGO",
            "OGGGGGGGGGGGGGGO",
            "OOOOOOOOOOOOOOOO",
            "................",
            "................"
    };

    private static final String[] PORTAL_MATRIX = {
            "..OOOOOOOOOOOO..",
            ".OGGGGGGGGGGGGO.",
            "OGGOOOOOOOOOOGGO",
            "OGGOLLTTTTDDOGGO",
            "OGGOLTTWWTTDOGGO",
            "OGGOLTWLLWTDOGGO",
            "OGGOLTWLLWTDOGGO",
            "OGGOLTWLLWTDOGGO",
            "OGGOLTWLLWTDOGGO",
            "OGGOLTTWWTTDOGGO",
            "OGGOLTTTTDDDOGGO",
            "OGGODDDDDDDDOGGO",
            "OGGOOOOOOOOOOGGO",
            ".OGGGGGGGGGGGGO.",
            "..OOOOOOOOOOOO..",
            "................"
    };

    private static final String[] SKULL_MATRIX = {
            "....OOOOOOOO....",
            "...OLLLLTTTDO...",
            "..OLLLLTTTTDDO..",
            ".OLLLTTTTTTDDDO.",
            ".OLLTTTTTTTTDDO.",
            ".OLTTOOTTTTOODO.",
            ".OLTTOOTTTTOODO.",
            ".OTTTTTTTTTTDDO.",
            "..OTTTTOOTTTDO..",
            "..OTTTDDDDDDDO..",
            "...OTDDDDDDDO...",
            "...OOWOGOWOGOO..",
            "...OOWOGOWOGOO..",
            "....OOOOOOOOO...",
            "................",
            "................"
    };

    private static final String[] STAR_MATRIX = {
            ".......OO.......",
            "......OLLO......",
            "......OLTO......",
            ".....OLLTTO.....",
            ".....OLTTDO.....",
            ".OOOOOLTTDOOOOO.",
            "OLLLLLLTTDDDDDDO",
            ".OLLTTTTTTTTDDO.",
            "..OLTTTTTTTTDO..",
            "...OTTTTTTDDO...",
            "...OTTTDDTDDO...",
            "..OTTDDOOTTDDO..",
            "..OTDDO..OTDDO..",
            ".ODDDO....ODDDO.",
            ".OOOO......OOOO.",
            "................"
    };

    private IconTextureCache() {}

    /**
     * Returns the runtime-tinted {@link Identifier} for the given icon and waypoint ARGB color.
     */
    public static Identifier getTintedTexture(WaypointIcon icon, int argbColor) {
        int rgb = argbColor & 0x00FFFFFF;
        String key = icon.name().toLowerCase() + "_" + String.format("%06x", rgb);

        Identifier cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        NativeImage image = icon == WaypointIcon.FLAG
                ? buildTintedFlag(rgb)
                : buildMatrixIcon(getMatrix(icon), rgb);

        if (image == null) {
            return icon.getTexture();
        }

        Identifier id = Identifier.fromNamespaceAndPath(SkyrimCompassClient.MOD_ID, "dynamic/icon_" + key);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "skyrimcompass_" + key, image));
        CACHE.put(key, id);
        return id;
    }

    public static int getIconSize(WaypointIcon icon) {
        return icon == WaypointIcon.FLAG ? 14 : 16;
    }

    private static NativeImage buildTintedFlag(int rgb) {
        Minecraft client = Minecraft.getInstance();
        Optional<Resource> resOpt = client.getResourceManager().getResource(WaypointIcon.FLAG.getTexture());
        if (resOpt.isEmpty()) {
            return null;
        }

        try (InputStream is = resOpt.get().open()) {
            NativeImage src = NativeImage.read(is);
            int base = 0xFF000000 | rgb;
            // Exact identity with flag_original.png when using original red
            int light = (base == FLAG_ORIG_BASE) ? FLAG_ORIG_LIGHT : adjustBrightness(base, 0.30f);
            int shadow = (base == FLAG_ORIG_BASE) ? FLAG_ORIG_SHADOW : adjustBrightness(base, -0.30f);

            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    int px = src.getPixel(x, y);
                    if (px == FLAG_ORIG_BASE) {
                        src.setPixel(x, y, base);
                    } else if (px == FLAG_ORIG_LIGHT) {
                        src.setPixel(x, y, light);
                    } else if (px == FLAG_ORIG_SHADOW) {
                        src.setPixel(x, y, shadow);
                    }
                }
            }
            return src;
        } catch (IOException e) {
            SkyrimCompassClient.LOGGER.error("Failed to build tinted flag texture", e);
            return null;
        }
    }

    private static NativeImage buildMatrixIcon(String[] matrix, int rgb) {
        NativeImage img = new NativeImage(16, 16, false);
        int base = 0xFF000000 | rgb;
        int light = adjustBrightness(base, 0.30f);
        int shadow = adjustBrightness(base, -0.30f);

        for (int y = 0; y < 16; y++) {
            String row = matrix[y];
            for (int x = 0; x < 16; x++) {
                char c = row.charAt(x);
                int col = switch (c) {
                    case 'O' -> COL_OUTLINE;
                    case 'T' -> base;
                    case 'L' -> light;
                    case 'D' -> shadow;
                    case 'W' -> COL_WHITE;
                    case 'B' -> COL_WOOD;
                    case 'G' -> COL_GRAY;
                    default -> 0x00000000;
                };
                img.setPixel(x, y, col);
            }
        }
        return img;
    }

    /**
     * Adjusts brightness by {@code delta} (+0.30f = +30% toward white, -0.30f = -30% toward black).
     */
    public static int adjustBrightness(int argb, float delta) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;

        if (delta >= 0.0f) {
            r = Mth.clamp(Math.round(r + (255 - r) * delta), 0, 255);
            g = Mth.clamp(Math.round(g + (255 - g) * delta), 0, 255);
            b = Mth.clamp(Math.round(b + (255 - b) * delta), 0, 255);
        } else {
            float factor = 1.0f + delta;
            r = Mth.clamp(Math.round(r * factor), 0, 255);
            g = Mth.clamp(Math.round(g * factor), 0, 255);
            b = Mth.clamp(Math.round(b * factor), 0, 255);
        }
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static String[] getMatrix(WaypointIcon icon) {
        return switch (icon) {
            case DIAMOND -> DIAMOND_MATRIX;
            case HOME -> HOME_MATRIX;
            case MINE -> MINE_MATRIX;
            case VILLAGE -> VILLAGE_MATRIX;
            case PORTAL -> PORTAL_MATRIX;
            case SKULL -> SKULL_MATRIX;
            case STAR -> STAR_MATRIX;
            case FLAG -> DIAMOND_MATRIX; // Unreachable; FLAG uses buildTintedFlag
        };
    }
}
