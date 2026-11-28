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
 *   <li>All other icons are generated from deterministic 16x16 character matrices (from {@code icons_2.py})
 *   where tintable characters ({@code T}, {@code L}, {@code D}, {@code H}, {@code E}, {@code e})
 *   derive from the waypoint color at runtime.</li>
 * </ul>
 */
public final class IconTextureCache {

    private static final int W = 16;

    // Fixed palette from icons_2.py
    private static final int COL_OUTLINE    = 0xFF14141C; // O (20,20,28)
    private static final int COL_WHITE      = 0xFFF5F5F5; // W (245,245,245)
    private static final int COL_GRAY       = 0xFF828696; // G (130,134,150)
    private static final int COL_GRAY_LIGHT = 0xFFCDD2DE; // g (205,210,222)
    private static final int COL_WINDOW     = 0xFF8CC8F0; // w (140,200,240)
    private static final int COL_CHIMNEY_DK = 0xFF5A5C69; // q (90,92,105)
    private static final int COL_WOOD_LIGHT = 0xFFCDA05F; // h (205,160,95)
    private static final int COL_WOOD       = 0xFF966432; // B (150,100,50)
    private static final int COL_WOOD_DARK  = 0xFF5F3E1C; // b (95,62,28)
    private static final int COL_OBS_DARK   = 0xFF160A26; // K (22,10,38)
    private static final int COL_OBS_MID    = 0xFF3A2658; // N (58,38,88)

    // Original red cloth tones in flag_original.png (ARGB)
    private static final int FLAG_ORIG_BASE   = 0xFFB84A39;
    private static final int FLAG_ORIG_LIGHT  = 0xFFE07B53;
    private static final int FLAG_ORIG_SHADOW = 0xFF6E2C26;

    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private static final char[][] DIAMOND_MATRIX = outline(buildDiamond());
    private static final char[][] STAR_MATRIX    = outline(buildStar());
    private static final char[][] PORTAL_MATRIX  = outline(buildPortal());
    private static final char[][] SKULL_MATRIX   = outline(buildSkull());
    private static final char[][] MINE_MATRIX    = outline(buildMine());
    private static final char[][] VILLAGE_MATRIX = outline(buildVillage());
    private static final char[][] HOME_MATRIX    = outline(buildHome());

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

    private static NativeImage buildMatrixIcon(char[][] matrix, int rgb) {
        NativeImage img = new NativeImage(W, W, false);
        int base = 0xFF000000 | rgb;
        int colL = scaleColor(base, 1.30f);
        int colD = scaleColor(base, 0.65f);
        int colH = mixWhite(base, 0.60f);
        int colE = scaleColor(base, 0.45f);
        int cole = scaleColor(base, 0.50f);

        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                char c = matrix[y][x];
                int col = switch (c) {
                    case 'T' -> base;
                    case 'L' -> colL;
                    case 'D' -> colD;
                    case 'H' -> colH;
                    case 'E' -> colE;
                    case 'e' -> cole;
                    case 'O' -> COL_OUTLINE;
                    case 'W' -> COL_WHITE;
                    case 'G' -> COL_GRAY;
                    case 'g' -> COL_GRAY_LIGHT;
                    case 'w' -> COL_WINDOW;
                    case 'q' -> COL_CHIMNEY_DK;
                    case 'h' -> COL_WOOD_LIGHT;
                    case 'B' -> COL_WOOD;
                    case 'b' -> COL_WOOD_DARK;
                    case 'K' -> COL_OBS_DARK;
                    case 'N' -> COL_OBS_MID;
                    default -> 0x00000000;
                };
                img.setPixel(x, y, col);
            }
        }
        return img;
    }

    private static char[][] getMatrix(WaypointIcon icon) {
        return switch (icon) {
            case DIAMOND -> DIAMOND_MATRIX;
            case STAR    -> STAR_MATRIX;
            case PORTAL  -> PORTAL_MATRIX;
            case SKULL   -> SKULL_MATRIX;
            case MINE    -> MINE_MATRIX;
            case VILLAGE -> VILLAGE_MATRIX;
            case HOME    -> HOME_MATRIX;
            case FLAG    -> DIAMOND_MATRIX; // Unreachable; FLAG uses buildTintedFlag
        };
    }

    // --- Color helpers ---

    private static int scaleColor(int argb, float factor) {
        int r = Mth.clamp((int) (((argb >>> 16) & 0xFF) * factor), 0, 255);
        int g = Mth.clamp((int) (((argb >>> 8) & 0xFF) * factor), 0, 255);
        int b = Mth.clamp((int) ((argb & 0xFF) * factor), 0, 255);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int mixWhite(int argb, float amount) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        r = Mth.clamp((int) (r + (255 - r) * amount), 0, 255);
        g = Mth.clamp((int) (g + (255 - g) * amount), 0, 255);
        b = Mth.clamp((int) (b + (255 - b) * amount), 0, 255);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int adjustBrightness(int argb, float delta) {
        if (delta >= 0.0f) {
            return mixWhite(argb, delta);
        }
        return scaleColor(argb, 1.0f + delta);
    }

    // --- Matrix builders (1:1 port of icons_2.py) ---

    private static char[][] blank() {
        char[][] g = new char[W][W];
        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                g[y][x] = '.';
            }
        }
        return g;
    }

    private static void put(char[][] g, int y, int x, String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '.') {
                g[y][x + i] = c;
            }
        }
    }

    private static char[][] center(String[] rows) {
        char[][] g = blank();
        int t = (W - rows.length) / 2;
        for (int i = 0; i < rows.length; i++) {
            String r = rows[i];
            int leftPad = (W - r.length()) / 2;
            for (int x = 0; x < r.length(); x++) {
                g[t + i][leftPad + x] = r.charAt(x);
            }
        }
        return g;
    }

    private static char[][] outline(char[][] g) {
        char[][] o = new char[W][W];
        for (int y = 0; y < W; y++) {
            System.arraycopy(g[y], 0, o[y], 0, W);
        }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                if (g[y][x] == '.') {
                    for (int[] d : dirs) {
                        int yy = y + d[0];
                        int xx = x + d[1];
                        if (yy >= 0 && yy < W && xx >= 0 && xx < W && g[yy][xx] != '.') {
                            o[y][x] = 'O';
                            break;
                        }
                    }
                }
            }
        }
        return o;
    }

    private static void bres(char[][] g, int x0, int y0, int x1, int y1, char c) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            g[y0][x0] = c;
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx)  { err += dx; y0 += sy; }
        }
    }

    private static boolean polyInside(double[][] poly, double px, double py) {
        boolean c = false;
        int j = poly.length - 1;
        for (int i = 0; i < poly.length; i++) {
            double xi = poly[i][0], yi = poly[i][1];
            double xj = poly[j][0], yj = poly[j][1];
            if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) {
                c = !c;
            }
            j = i;
        }
        return c;
    }

    private static char[][] buildDiamond() {
        char[][] g = blank();
        double[][] outer = {{4, 3}, {12, 3}, {15, 6.5}, {8, 14}, {1, 6.5}};
        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                if (polyInside(outer, x + 0.5, y + 0.5)) {
                    if (y <= 5) {
                        if (x + 0.5 < 6.2 - (y - 3) * 0.9) g[y][x] = 'L';
                        else if (x + 0.5 > 9.8 + (y - 3) * 0.9) g[y][x] = 'D';
                        else g[y][x] = (y <= 4) ? 'H' : 'T';
                    } else {
                        double lx = 4 + (y - 6) * (3.2 / 7.0);
                        double rx = 11 - (y - 6) * (2.6 / 7.0);
                        if (x + 0.5 < lx) g[y][x] = 'L';
                        else if (x + 0.5 > rx + 0.5) g[y][x] = 'D';
                        else g[y][x] = 'T';
                    }
                }
            }
        }
        bres(g, 6, 3, 4, 5, 'E');
        bres(g, 9, 3, 11, 5, 'E');
        for (int x = 1; x < 15; x++) {
            if (g[6][x] != '.') {
                g[6][x] = (g[6][x] != 'D') ? 'D' : 'e';
            }
        }
        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                if (g[y][x] == 'E' && !polyInside(outer, x + 0.5, y + 0.5)) {
                    g[y][x] = '.';
                }
            }
        }
        return g;
    }

    private static char[][] buildStar() {
        char[][] g = blank();
        double cx = 7.5, cy = 8.4, bigR = 7.2, smallR = 3.5;
        double[][] pts = new double[10][2];
        for (int k = 0; k < 10; k++) {
            double a = -Math.PI / 2.0 + k * Math.PI / 5.0;
            double rad = (k % 2 == 0) ? bigR : smallR;
            pts[k][0] = cx + rad * Math.cos(a);
            pts[k][1] = cy + rad * Math.sin(a);
        }
        double twoPi = 2.0 * Math.PI;
        for (int y = 0; y < W; y++) {
            for (int x = 0; x < W; x++) {
                double px = x + 0.5, py = y + 0.5;
                if (polyInside(pts, px, py)) {
                    double th = Math.atan2(py - cy, px - cx);
                    double dist = Math.hypot(px - cx, py - cy);
                    Double best = null;
                    for (int k = 0; k < 5; k++) {
                        double phi = -Math.PI / 2.0 + k * twoPi / 5.0;
                        double d = (((th - phi + Math.PI) % twoPi) + twoPi) % twoPi - Math.PI;
                        if (best == null || Math.abs(d) < Math.abs(best)) {
                            best = d;
                        }
                    }
                    g[y][x] = (dist < 1.4) ? 'T' : (best < 0 ? 'L' : 'D');
                }
            }
        }
        g[3][6] = 'W';
        return g;
    }

    private static char[][] buildPortal() {
        String[] inner = {
                "DTTLLT", "TTLLTD", "TLLTDD", "LLTDDT", "LTDDTT",
                "TDDTLL", "DDTLLT", "DTLLTT", "TLLTTD", "LLTTDD"
        };
        String[] rows = new String[4 + inner.length];
        rows[0] = "NKNNKNKNNK";
        rows[1] = "KNKNKNNKNN";
        for (int i = 0; i < inner.length; i++) {
            rows[2 + i] = "NK" + inner[i] + "KN";
        }
        rows[12] = "NNKNKKNKNK";
        rows[13] = "KNNKNKNNKN";
        return center(rows);
    }

    private static char[][] buildSkull() {
        return center(new String[]{
                "LLTTTTDD",
                "LLTTTTTTDD",
                "LLTTTTTTTTDD",
                "LTTTTTTTTTTD",
                "LTOOOTTOOOTD",
                "LTOOOTTOOOTD",
                "LTTTTOOTTTDD",
                "LTTTTTTTDD",
                "LWWOWWOWWD",
                "TWWOWWOWWD",
                "LTTTTTDD"
        });
    }

    private static char[][] buildMine() {
        char[][] g = blank();
        for (int y = 4; y < 15; y++) {
            int[][] handle = {{14 - y, 'h'}, {15 - y, 'B'}, {16 - y, 'b'}};
            for (int[] cell : handle) {
                int x = cell[0];
                if (x >= 1 && x <= 14) {
                    g[y][x] = (char) cell[1];
                }
            }
        }
        for (int y = 1; y < 15; y++) {
            for (int x = 1; x < 15; x++) {
                int sv = x + y - 15;
                int p = x - y;
                if (Math.abs(sv) <= 9.5) {
                    double pc = 7.5 - 0.045 * sv * sv;
                    double th = Math.max(0.7, 2.4 - 0.15 * Math.abs(sv));
                    if (Math.abs(p - pc) <= th) {
                        g[y][x] = (p > pc + 0.7) ? 'L' : ((p < pc - 0.7) ? 'D' : 'T');
                    }
                }
            }
        }
        g[3][12] = 'B';
        g[4][13] = 'b';
        return g;
    }

    private static char[][] buildVillage() {
        char[][] g = blank();
        String[] smallRoof = {".LD.", "LTTD"};
        String[] bigRoof   = {".LD.", "LTTD", "LTTD"};
        String[] smallBody = {"WWWW", "WGGW", "WBBW", "WBBW"};
        String[] bigBody   = {"WWWW", "WGGW", "WWWW", "WBBW", "WBBW"};
        placeHouse(g, 1, smallRoof, smallBody, 13);
        placeHouse(g, 11, smallRoof, smallBody, 13);
        placeHouse(g, 6, bigRoof, bigBody, 13);
        return g;
    }

    private static void placeHouse(char[][] g, int x, String[] roof, String[] body, int base) {
        int total = roof.length + body.length;
        int top = base - total + 1;
        for (int i = 0; i < roof.length; i++) put(g, top + i, x, roof[i]);
        for (int i = 0; i < body.length; i++) put(g, top + roof.length + i, x, body[i]);
    }

    private static char[][] buildHome() {
        char[][] g = blank();
        for (int y = 1; y < 5; y++) {
            g[y][11] = 'G';
            g[y][12] = 'q';
        }
        g[1][11] = 'q';
        String[] roof = {"LTTD", "LLTTDD", "LLLTTDDD", "LLLLTTDDDD", "LLLLLTTDDDDD", "TTTTTTDDEEEEEE"};
        for (int i = 0; i < roof.length; i++) {
            put(g, 3 + i, (W - roof[i].length()) / 2, roof[i]);
        }
        String[] walls = {"gggggggggg", "WWWWWWWWWg", "WwwWBbWwwg", "WwwWBbWwwg", "WWWWBbWWWg", "WWWWBbWWWg"};
        for (int i = 0; i < walls.length; i++) {
            put(g, 9 + i, 3, walls[i]);
        }
        return g;
    }
}
