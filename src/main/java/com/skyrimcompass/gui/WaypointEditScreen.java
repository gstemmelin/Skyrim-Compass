package com.skyrimcompass.gui;

import com.skyrimcompass.waypoints.IconTextureCache;
import com.skyrimcompass.waypoints.Waypoint;
import com.skyrimcompass.waypoints.WaypointIcon;
import com.skyrimcompass.waypoints.WaypointManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Screen for creating or editing a waypoint's properties.
 */
public class WaypointEditScreen extends Screen {
    private static final List<String> DIMENSIONS = List.of(
            "minecraft:overworld",
            "minecraft:the_nether",
            "minecraft:the_end"
    );

    private static final int[] COLOR_PRESETS = {
            0xFFFFD700, // Gold
            0xFFFF5555, // Red
            0xFF55FFFF, // Cyan
            0xFF55FF55, // Green
            0xFFAA55FF, // Purple
            0xFFFFAA00, // Orange
            0xFFFFFFFF, // White
            0xFFFF77CC  // Pink
    };

    private final Screen parent;
    private final Waypoint existing;

    private EditBox nameBox;
    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    private EditBox colorBox;

    private String selectedDimension;
    private WaypointIcon selectedIcon;
    private int selectedColor;
    private int colorPresetIdx = 0;

    public WaypointEditScreen(Screen parent, Waypoint existing) {
        super(Component.translatable(existing == null
                ? "screen.skyrimcompass.edit.title_new"
                : "screen.skyrimcompass.edit.title_edit"));
        this.parent = parent;
        this.existing = existing;

        Minecraft client = Minecraft.getInstance();
        if (existing != null) {
            this.selectedDimension = existing.dimension;
            this.selectedIcon = existing.icon != null ? existing.icon : WaypointIcon.DIAMOND;
            this.selectedColor = existing.color;
        } else {
            this.selectedDimension = WaypointManager.getCurrentDimension(client);
            this.selectedIcon = WaypointIcon.DIAMOND;
            this.selectedColor = COLOR_PRESETS[0];
        }
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = 42;
        int fieldW = 200;

        Minecraft client = Minecraft.getInstance();
        String initName = existing != null ? existing.name : "Waypoint";
        double initX = existing != null ? existing.x : (client.player != null ? Math.round(client.player.getX() * 10.0) / 10.0 : 0);
        double initY = existing != null ? existing.y : (client.player != null ? Math.round(client.player.getY() * 10.0) / 10.0 : 64);
        double initZ = existing != null ? existing.z : (client.player != null ? Math.round(client.player.getZ() * 10.0) / 10.0 : 0);

        this.nameBox = new EditBox(this.font, centerX - fieldW / 2, startY, fieldW, 20,
                Component.translatable("screen.skyrimcompass.edit.name"));
        this.nameBox.setMaxLength(48);
        this.nameBox.setValue(initName);
        this.addRenderableWidget(this.nameBox);

        int coordW = 62;
        int coordY = startY + 34;
        this.xBox = new EditBox(this.font, centerX - fieldW / 2, coordY, coordW, 20, Component.literal("X"));
        this.xBox.setValue(String.valueOf(initX));
        this.addRenderableWidget(this.xBox);

        this.yBox = new EditBox(this.font, centerX - coordW / 2, coordY, coordW, 20, Component.literal("Y"));
        this.yBox.setValue(String.valueOf(initY));
        this.addRenderableWidget(this.yBox);

        this.zBox = new EditBox(this.font, centerX + fieldW / 2 - coordW, coordY, coordW, 20, Component.literal("Z"));
        this.zBox.setValue(String.valueOf(initZ));
        this.addRenderableWidget(this.zBox);

        // Dimension cycle button
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.edit.dimension", formatDimension(selectedDimension)),
                btn -> {
                    int idx = DIMENSIONS.indexOf(selectedDimension);
                    selectedDimension = DIMENSIONS.get((idx + 1) % DIMENSIONS.size());
                    btn.setMessage(Component.translatable("screen.skyrimcompass.edit.dimension", formatDimension(selectedDimension)));
                }
        ).bounds(centerX - fieldW / 2, startY + 64, fieldW, 20).build());

        // Icon cycle button
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.edit.icon", selectedIcon.getDisplayName()),
                btn -> {
                    selectedIcon = selectedIcon.next();
                    btn.setMessage(Component.translatable("screen.skyrimcompass.edit.icon", selectedIcon.getDisplayName()));
                }
        ).bounds(centerX - fieldW / 2, startY + 90, fieldW, 20).build());

        // Color hex input + preset cycler
        this.colorBox = new EditBox(this.font, centerX - fieldW / 2, startY + 116, 110, 20,
                Component.translatable("screen.skyrimcompass.edit.color"));
        this.colorBox.setMaxLength(9);
        this.colorBox.setValue(String.format("#%06X", selectedColor & 0xFFFFFF));
        this.colorBox.setResponder(text -> {
            try {
                String clean = text.startsWith("#") ? text.substring(1) : text;
                if (clean.length() == 6) {
                    selectedColor = 0xFF000000 | Integer.parseInt(clean, 16);
                }
            } catch (NumberFormatException ignored) {
            }
        });
        this.addRenderableWidget(this.colorBox);

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.edit.color_preset"),
                btn -> {
                    colorPresetIdx = (colorPresetIdx + 1) % COLOR_PRESETS.length;
                    selectedColor = COLOR_PRESETS[colorPresetIdx];
                    this.colorBox.setValue(String.format("#%06X", selectedColor & 0xFFFFFF));
                }
        ).bounds(centerX + fieldW / 2 - 84, startY + 116, 84, 20).build());

        // Save & Cancel
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.save"),
                btn -> saveAndClose()
        ).bounds(centerX - fieldW / 2, startY + 150, 96, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.skyrimcompass.cancel"),
                btn -> onClose()
        ).bounds(centerX + fieldW / 2 - 96, startY + 150, 96, 20).build());
    }

    private void saveAndClose() {
        String name = this.nameBox.getValue().trim();
        if (name.isEmpty()) {
            name = "Waypoint";
        }
        double x = parseDouble(this.xBox.getValue(), 0);
        double y = parseDouble(this.yBox.getValue(), 64);
        double z = parseDouble(this.zBox.getValue(), 0);

        if (existing != null) {
            existing.name = name;
            existing.x = x;
            existing.y = y;
            existing.z = z;
            existing.dimension = selectedDimension;
            existing.icon = selectedIcon;
            existing.color = selectedColor;
            WaypointManager.get().update(existing);
        } else {
            Waypoint wp = new Waypoint(name, x, y, z, selectedDimension, selectedColor, selectedIcon, true, false);
            WaypointManager.get().add(wp);
        }
        onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 16, 0xFFFFFFFF, true);

        int centerX = this.width / 2;
        graphics.text(this.font, Component.translatable("screen.skyrimcompass.edit.name"), centerX - 100, 32, 0xFFCCCCCC, false);
        graphics.text(this.font, "X / Y / Z", centerX - 100, 66, 0xFFCCCCCC, false);

        // Icon preview inside the icon selector button (startY = 42, button at startY + 90 = 132)
        int iconSize = IconTextureCache.getIconSize(selectedIcon);
        int iconOffset = (16 - iconSize) / 2;
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                IconTextureCache.getTintedTexture(selectedIcon, selectedColor),
                centerX + 100 - 20 + iconOffset, 134 + iconOffset,
                0.0f, 0.0f,
                iconSize, iconSize,
                iconSize, iconSize,
                0xFFFFFFFF
        );

        // Color preview square
        graphics.fill(centerX - 100, 184, centerX + 100, 188, selectedColor);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(this.parent);
    }

    private static double parseDouble(String text, double fallback) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String formatDimension(String dim) {
        return switch (dim) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> dim;
        };
    }
}
