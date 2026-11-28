package com.skyrimcompass.gui;

import com.skyrimcompass.config.CompassConfig;
import com.skyrimcompass.hud.CompassHudRenderer;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointIcon;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;

/**
 * Interactive HUD layout editor allowing the user to drag, resize,
 * and scale the Skyrim compass bar directly with the mouse.
 */
public class CompassLayoutScreen extends Screen {

    private enum DragMode {
        NONE,
        MOVE,
        RESIZE_LEFT,
        RESIZE_RIGHT,
        RESIZE_BOTTOM,
        SCALE_CORNER
    }

    private final Screen parent;

    // Backup for Cancel
    private final int origOffsetX;
    private final int origOffsetY;
    private final int origBarWidth;
    private final int origBarHeight;
    private final float origScale;

    private DragMode dragMode = DragMode.NONE;
    private double dragStartMouseX;
    private double dragStartMouseY;
    private int dragStartOffsetX;
    private int dragStartOffsetY;
    private int dragStartWidth;
    private int dragStartHeight;
    private float dragStartScale;

    public CompassLayoutScreen(Screen parent) {
        super(Component.translatable("screen.skyrimcompass.layout.title"));
        this.parent = parent;

        CompassConfig cfg = CompassConfig.get();
        this.origOffsetX = cfg.offsetX;
        this.origOffsetY = cfg.offsetY;
        this.origBarWidth = cfg.barWidth;
        this.origBarHeight = cfg.barHeight;
        this.origScale = cfg.scale;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int bottomY = this.height - 28;

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.save"),
                btn -> {
                    CompassConfig.save();
                    Minecraft.getInstance().setScreenAndShow(this.parent);
                }
        ).bounds(centerX - 154, bottomY, 100, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.layout.reset"),
                btn -> {
                    CompassConfig defaults = new CompassConfig();
                    CompassConfig cfg = CompassConfig.get();
                    cfg.offsetX = defaults.offsetX;
                    cfg.offsetY = defaults.offsetY;
                    cfg.barWidth = defaults.barWidth;
                    cfg.barHeight = defaults.barHeight;
                    cfg.scale = defaults.scale;
                }
        ).bounds(centerX - 50, bottomY, 100, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.cancel"),
                btn -> onClose()
        ).bounds(centerX + 54, bottomY, 100, 20).build());
    }

    private Bounds getBarScreenBounds() {
        CompassConfig cfg = CompassConfig.get();
        float cx = (this.width / 2.0f) + cfg.offsetX;
        float top = cfg.offsetY;
        float halfW = (cfg.barWidth / 2.0f) * cfg.scale;
        float h = cfg.barHeight * cfg.scale;
        return new Bounds(
                Math.round(cx - halfW),
                Math.round(top),
                Math.round(cx + halfW),
                Math.round(top + h)
        );
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (super.mouseClicked(event, isDoubleClick)) {
            return true;
        }
        if (event.button() != 0) {
            return false;
        }

        double mx = event.x();
        double my = event.y();
        Bounds b = getBarScreenBounds();
        CompassConfig cfg = CompassConfig.get();

        // Check corner scale handle (bottom-right)
        if (Math.abs(mx - b.x2) <= 7 && Math.abs(my - b.y2) <= 7) {
            dragMode = DragMode.SCALE_CORNER;
        } else if (Math.abs(mx - b.x1) <= 6 && my >= b.y1 - 4 && my <= b.y2 + 4) {
            dragMode = DragMode.RESIZE_LEFT;
        } else if (Math.abs(mx - b.x2) <= 6 && my >= b.y1 - 4 && my <= b.y2 + 4) {
            dragMode = DragMode.RESIZE_RIGHT;
        } else if (Math.abs(my - b.y2) <= 6 && mx >= b.x1 && mx <= b.x2) {
            dragMode = DragMode.RESIZE_BOTTOM;
        } else if (mx >= b.x1 && mx <= b.x2 && my >= b.y1 && my <= b.y2) {
            dragMode = DragMode.MOVE;
        } else {
            dragMode = DragMode.NONE;
            return false;
        }

        dragStartMouseX = mx;
        dragStartMouseY = my;
        dragStartOffsetX = cfg.offsetX;
        dragStartOffsetY = cfg.offsetY;
        dragStartWidth = cfg.barWidth;
        dragStartHeight = cfg.barHeight;
        dragStartScale = cfg.scale;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragMode == DragMode.NONE) {
            return super.mouseDragged(event, dragX, dragY);
        }

        CompassConfig cfg = CompassConfig.get();
        double dx = event.x() - dragStartMouseX;
        double dy = event.y() - dragStartMouseY;

        switch (dragMode) {
            case MOVE -> {
                int newX = Mth.clamp((int) Math.round(dragStartOffsetX + dx), -this.width / 2 + 20, this.width / 2 - 20);
                // Snap to horizontal center
                if (Math.abs(newX) <= 5) {
                    newX = 0;
                }
                cfg.offsetX = newX;
                cfg.offsetY = Mth.clamp((int) Math.round(dragStartOffsetY + dy), 0, this.height - 50);
            }
            case RESIZE_LEFT -> {
                int deltaW = (int) Math.round((-dx * 2.0) / Math.max(0.5f, cfg.scale));
                cfg.barWidth = Mth.clamp(dragStartWidth + deltaW, 120, 480);
            }
            case RESIZE_RIGHT -> {
                int deltaW = (int) Math.round((dx * 2.0) / Math.max(0.5f, cfg.scale));
                cfg.barWidth = Mth.clamp(dragStartWidth + deltaW, 120, 480);
            }
            case RESIZE_BOTTOM -> {
                int deltaH = (int) Math.round(dy / Math.max(0.5f, cfg.scale));
                cfg.barHeight = Mth.clamp(dragStartHeight + deltaH, 14, 36);
            }
            case SCALE_CORNER -> {
                float deltaScale = (float) ((dx + dy) * 0.005);
                cfg.scale = Mth.clamp(Math.round((dragStartScale + deltaScale) * 20.0f) / 20.0f, 0.5f, 2.0f);
            }
            default -> {}
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragMode != DragMode.NONE) {
            dragMode = DragMode.NONE;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        CompassConfig cfg = CompassConfig.get();
        float step = scrollY > 0 ? 0.05f : -0.05f;
        cfg.scale = Mth.clamp(Math.round((cfg.scale + step) * 20.0f) / 20.0f, 0.5f, 2.0f);
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        Minecraft client = Minecraft.getInstance();
        CompassConfig cfg = CompassConfig.get();

        // Render live compass preview
        float yaw = client.player != null ? Mth.wrapDegrees(client.player.getYRot(partialTick)) : 180.0f;
        double px = client.player != null ? client.player.getX() : 0.0;
        double py = client.player != null ? client.player.getY() : 64.0;
        double pz = client.player != null ? client.player.getZ() : 0.0;

        List<Waypoint> previewWaypoints;
        if (client.player != null && client.level != null) {
            previewWaypoints = WaypointManager.get().getVisibleForDimension(WaypointManager.getCurrentDimension(client));
        } else {
            previewWaypoints = List.of(
                    new Waypoint("Preview", 0, 80, -30, "minecraft:overworld", 0xFFFFD700, WaypointIcon.DIAMOND, true, false),
                    new Waypoint("Cave", 25, 40, -10, "minecraft:overworld", 0xFF55FFFF, WaypointIcon.MINE, true, false)
            );
        }

        CompassHudRenderer.renderCompass(graphics, this.font, yaw, px, py, pz, previewWaypoints);

        // Center snap guide line when centered
        if (cfg.offsetX == 0) {
            int cx = this.width / 2;
            graphics.fill(cx, 0, cx + 1, this.height - 36, 0x4455FFFF);
        }

        // Selection box & resize handles
        Bounds b = getBarScreenBounds();
        int highlight = 0xCCFFD700;
        graphics.fill(b.x1 - 1, b.y1 - 1, b.x2 + 1, b.y1, highlight);
        graphics.fill(b.x1 - 1, b.y2, b.x2 + 1, b.y2 + 1, highlight);
        graphics.fill(b.x1 - 1, b.y1, b.x1, b.y2, highlight);
        graphics.fill(b.x2, b.y1, b.x2 + 1, b.y2, highlight);

        // Left, right, bottom, and corner handles
        int midY = (b.y1 + b.y2) / 2;
        int midX = (b.x1 + b.x2) / 2;
        graphics.fill(b.x1 - 3, midY - 4, b.x1 + 2, midY + 4, 0xFFFFFFFF);
        graphics.fill(b.x2 - 2, midY - 4, b.x2 + 3, midY + 4, 0xFFFFFFFF);
        graphics.fill(midX - 4, b.y2 - 2, midX + 4, b.y2 + 3, 0xFFFFFFFF);
        graphics.fill(b.x2 - 3, b.y2 - 3, b.x2 + 4, b.y2 + 4, 0xFF55FFFF);

        // Live metrics & instructions
        String stats = String.format("X: %d  |  Y: %d  |  %dx%d  |  %.2fx",
                cfg.offsetX, cfg.offsetY, cfg.barWidth, cfg.barHeight, cfg.scale);
        int centerX = this.width / 2;
        graphics.text(this.font, this.title, centerX - this.font.width(this.title) / 2, this.height - 76, 0xFFFFFFFF, true);
        graphics.text(this.font, stats, centerX - this.font.width(stats) / 2, this.height - 62, 0xFFFFD700, true);

        Component hint = Component.translatable("screen.skyrimcompass.layout.hint");
        graphics.text(this.font, hint, centerX - this.font.width(hint) / 2, this.height - 48, 0xFFCCCCCC, true);
    }

    @Override
    public void onClose() {
        CompassConfig cfg = CompassConfig.get();
        cfg.offsetX = origOffsetX;
        cfg.offsetY = origOffsetY;
        cfg.barWidth = origBarWidth;
        cfg.barHeight = origBarHeight;
        cfg.scale = origScale;
        Minecraft.getInstance().setScreenAndShow(this.parent);
    }

    private record Bounds(int x1, int y1, int x2, int y2) {}
}
