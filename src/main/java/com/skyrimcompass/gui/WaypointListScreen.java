package com.skyrimcompass.gui;

import com.skyrimcompass.config.CompassConfigScreen;
import com.skyrimcompass.waypoints.IconTextureCache;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Waypoint management screen with live search, dimension filter,
 * visibility toggle, edit, and delete actions.
 */
public class WaypointListScreen extends Screen {
    private static final int ROW_HEIGHT = 24;

    private final Screen parent;
    private EditBox searchBox;
    private boolean currentDimensionOnly = false;
    private int scrollOffset = 0;

    private final List<Waypoint> filtered = new ArrayList<>();
    private final List<Button> rowButtons = new ArrayList<>();

    public WaypointListScreen(Screen parent) {
        super(Component.translatable("screen.skyrimcompass.list.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        this.searchBox = new EditBox(this.font, centerX - 150, 32, 190, 20,
                Component.translatable("screen.skyrimcompass.list.search"));
        this.searchBox.setHint(Component.translatable("screen.skyrimcompass.list.search_hint"));
        this.searchBox.setResponder(q -> {
            scrollOffset = 0;
            rebuildList();
        });
        this.addRenderableWidget(this.searchBox);

        this.addRenderableWidget(Button.builder(
                getFilterLabel(),
                btn -> {
                    currentDimensionOnly = !currentDimensionOnly;
                    btn.setMessage(getFilterLabel());
                    scrollOffset = 0;
                    rebuildList();
                }
        ).bounds(centerX + 46, 32, 104, 20).build());

        // Bottom toolbar
        int bottomY = this.height - 28;
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.list.new"),
                btn -> Minecraft.getInstance().setScreenAndShow(new WaypointEditScreen(this, null))
        ).bounds(centerX - 154, bottomY, 76, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.list.layout"),
                btn -> Minecraft.getInstance().setScreenAndShow(new CompassLayoutScreen(this))
        ).bounds(centerX - 74, bottomY, 74, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.list.settings"),
                btn -> Minecraft.getInstance().setScreenAndShow(CompassConfigScreen.createConfigScreen(this))
        ).bounds(centerX + 4, bottomY, 74, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.done"),
                btn -> onClose()
        ).bounds(centerX + 82, bottomY, 72, 20).build());

        rebuildList();
    }

    private void rebuildList() {
        for (Button b : rowButtons) {
            this.removeWidget(b);
        }
        rowButtons.clear();
        filtered.clear();

        Minecraft client = Minecraft.getInstance();
        String currentDim = WaypointManager.getCurrentDimension(client);
        String query = this.searchBox != null ? this.searchBox.getValue().trim().toLowerCase(Locale.ROOT) : "";

        for (Waypoint wp : WaypointManager.get().getAll()) {
            if (currentDimensionOnly && !currentDim.equals(wp.dimension)) {
                continue;
            }
            if (!query.isEmpty()) {
                boolean matchesName = wp.name != null && wp.name.toLowerCase(Locale.ROOT).contains(query);
                boolean matchesDim = wp.dimension != null && wp.dimension.toLowerCase(Locale.ROOT).contains(query);
                if (!matchesName && !matchesDim) {
                    continue;
                }
            }
            filtered.add(wp);
        }

        int listTop = 62;
        int listBottom = this.height - 38;
        int maxVisible = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
        int maxScroll = Math.max(0, filtered.size() - maxVisible);
        if (scrollOffset > maxScroll) {
            scrollOffset = maxScroll;
        }

        int centerX = this.width / 2;
        int end = Math.min(filtered.size(), scrollOffset + maxVisible);
        for (int i = scrollOffset; i < end; i++) {
            Waypoint wp = filtered.get(i);
            int rowY = listTop + (i - scrollOffset) * ROW_HEIGHT;

            Button toggleBtn = Button.builder(
                    Component.literal(wp.visible ? "ON" : "OFF"),
                    btn -> {
                        WaypointManager.get().toggleVisibility(wp.id);
                        rebuildList();
                    }
            ).bounds(centerX + 46, rowY, 34, 20).build();

            Button editBtn = Button.builder(
                    Component.translatable("screen.skyrimcompass.list.edit"),
                    btn -> Minecraft.getInstance().setScreenAndShow(new WaypointEditScreen(this, wp))
            ).bounds(centerX + 83, rowY, 42, 20).build();

            Button delBtn = Button.builder(
                    Component.literal("X"),
                    btn -> {
                        WaypointManager.get().remove(wp.id);
                        rebuildList();
                    }
            ).bounds(centerX + 128, rowY, 22, 20).build();

            rowButtons.add(toggleBtn);
            rowButtons.add(editBtn);
            rowButtons.add(delBtn);
            this.addRenderableWidget(toggleBtn);
            this.addRenderableWidget(editBtn);
            this.addRenderableWidget(delBtn);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int listTop = 62;
        int listBottom = this.height - 38;
        int maxVisible = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
        int maxScroll = Math.max(0, filtered.size() - maxVisible);

        if (scrollY < 0 && scrollOffset < maxScroll) {
            scrollOffset++;
            rebuildList();
            return true;
        } else if (scrollY > 0 && scrollOffset > 0) {
            scrollOffset--;
            rebuildList();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        graphics.text(this.font, this.title, centerX - this.font.width(this.title) / 2, 12, 0xFFFFFFFF, true);

        int listTop = 62;
        int listBottom = this.height - 38;
        int maxVisible = Math.max(1, (listBottom - listTop) / ROW_HEIGHT);
        int end = Math.min(filtered.size(), scrollOffset + maxVisible);

        if (filtered.isEmpty()) {
            Component emptyMsg = Component.translatable("screen.skyrimcompass.list.empty");
            graphics.text(this.font, emptyMsg, centerX - this.font.width(emptyMsg) / 2, listTop + 20, 0xFFAAAAAA, false);
            return;
        }

        for (int i = scrollOffset; i < end; i++) {
            Waypoint wp = filtered.get(i);
            int rowY = listTop + (i - scrollOffset) * ROW_HEIGHT;

            // Row background
            graphics.fill(centerX - 150, rowY, centerX + 42, rowY + 20, 0x55000000);
            // Runtime-tinted icon preview
            int size = IconTextureCache.getIconSize(wp.icon);
            int offset = (16 - size) / 2;
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    IconTextureCache.getTintedTexture(wp.icon, wp.color),
                    centerX - 148 + offset, rowY + 2 + offset,
                    0.0f, 0.0f,
                    size, size,
                    size, size,
                    0xFFFFFFFF
            );

            String coords = String.format("(%d, %d, %d)", Math.round(wp.x), Math.round(wp.y), Math.round(wp.z));
            int textColor = wp.visible ? 0xFFFFFFFF : 0xFF888888;
            graphics.text(this.font, wp.name, centerX - 127, rowY + 2, textColor, false);
            graphics.text(this.font, coords, centerX - 127, rowY + 11, 0xFFAAAAAA, false);
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(this.parent);
    }

    private Component getFilterLabel() {
        return Component.translatable(currentDimensionOnly
                ? "screen.skyrimcompass.list.filter_dim"
                : "screen.skyrimcompass.list.filter_all");
    }
}
