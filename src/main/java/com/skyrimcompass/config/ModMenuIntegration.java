package com.skyrimcompass.config;

import com.skyrimcompass.gui.CompassLayoutScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;

/**
 * Mod Menu integration providing a live-updating YACL configuration screen.
 */
public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuIntegration::createConfigScreen;
    }

    public static Screen createConfigScreen(Screen parent) {
        CompassConfig cfg = CompassConfig.get();
        CompassConfig defaults = new CompassConfig();

        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("config.skyrimcompass.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("config.skyrimcompass.category.general"))
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.enabled"))
                                .description(OptionDescription.of(Component.translatable("config.skyrimcompass.enabled.desc")))
                                .binding(defaults.enabled, () -> cfg.enabled, val -> cfg.enabled = val)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.auto_death"))
                                .description(OptionDescription.of(Component.translatable("config.skyrimcompass.auto_death.desc")))
                                .binding(defaults.autoDeathWaypoint, () -> cfg.autoDeathWaypoint, val -> cfg.autoDeathWaypoint = val)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.show_distances"))
                                .description(OptionDescription.of(Component.translatable("config.skyrimcompass.show_distances.desc")))
                                .binding(defaults.showDistances, () -> cfg.showDistances, val -> cfg.showDistances = val)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.max_distance"))
                                .description(OptionDescription.of(Component.translatable("config.skyrimcompass.max_distance.desc")))
                                .binding(defaults.maxWaypointDistance, () -> cfg.maxWaypointDistance, val -> cfg.maxWaypointDistance = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                                        .range(0, 10000)
                                        .step(50)
                                        .formatValue(val -> val == 0
                                                ? Component.translatable("config.skyrimcompass.unlimited")
                                                : Component.literal(val + " m")))
                                .build())
                        .option(Option.<CompassConfig.IconStyle>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.icon_style"))
                                .description(OptionDescription.of(Component.translatable("config.skyrimcompass.icon_style.desc")))
                                .binding(defaults.iconStyle, () -> cfg.iconStyle, val -> cfg.iconStyle = val)
                                .controller(opt -> EnumControllerBuilder.create(opt)
                                        .enumClass(CompassConfig.IconStyle.class)
                                        .formatValue(v -> Component.translatable("config.skyrimcompass.icon_style." + v.name().toLowerCase())))
                                .build())
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("config.skyrimcompass.category.appearance"))
                        .option(ButtonOption.createBuilder()
                                .name(Component.translatable("config.skyrimcompass.open_layout_editor"))
                                .description(OptionDescription.of(Component.translatable("config.skyrimcompass.open_layout_editor.desc")))
                                .action((screen, opt) -> Minecraft.getInstance().setScreenAndShow(new CompassLayoutScreen(screen)))
                                .build())
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.offset_x"))
                                .binding(defaults.offsetX, () -> cfg.offsetX, val -> cfg.offsetX = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(-300, 300).step(1))
                                .build())
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.offset_y"))
                                .binding(defaults.offsetY, () -> cfg.offsetY, val -> cfg.offsetY = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(1))
                                .build())
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.bar_width"))
                                .binding(defaults.barWidth, () -> cfg.barWidth, val -> cfg.barWidth = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(120, 480).step(4))
                                .build())
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.bar_height"))
                                .binding(defaults.barHeight, () -> cfg.barHeight, val -> cfg.barHeight = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(14, 36).step(1))
                                .build())
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.fov"))
                                .binding(defaults.compassFov, () -> cfg.compassFov, val -> cfg.compassFov = val)
                                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(90, 360).step(10))
                                .build())
                        .option(Option.<Float>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.scale"))
                                .binding(defaults.scale, () -> cfg.scale, val -> cfg.scale = val)
                                .controller(opt -> FloatSliderControllerBuilder.create(opt).range(0.5f, 2.0f).step(0.05f))
                                .build())
                        .option(Option.<Float>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.opacity"))
                                .binding(defaults.opacity, () -> cfg.opacity, val -> cfg.opacity = val)
                                .controller(opt -> FloatSliderControllerBuilder.create(opt).range(0.1f, 1.0f).step(0.05f))
                                .build())
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("config.skyrimcompass.category.colors"))
                        .option(Option.<Color>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.color.background"))
                                .binding(CompassConfig.toAwtColor(defaults.backgroundColor),
                                        () -> CompassConfig.toAwtColor(cfg.backgroundColor),
                                        val -> cfg.backgroundColor = CompassConfig.toArgb(val))
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(true))
                                .build())
                        .option(Option.<Color>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.color.border"))
                                .binding(CompassConfig.toAwtColor(defaults.borderColor),
                                        () -> CompassConfig.toAwtColor(cfg.borderColor),
                                        val -> cfg.borderColor = CompassConfig.toArgb(val))
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(true))
                                .build())
                        .option(Option.<Color>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.color.ticks"))
                                .binding(CompassConfig.toAwtColor(defaults.tickColor),
                                        () -> CompassConfig.toAwtColor(cfg.tickColor),
                                        val -> cfg.tickColor = CompassConfig.toArgb(val))
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(true))
                                .build())
                        .option(Option.<Color>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.color.cardinals"))
                                .binding(CompassConfig.toAwtColor(defaults.cardinalColor),
                                        () -> CompassConfig.toAwtColor(cfg.cardinalColor),
                                        val -> cfg.cardinalColor = CompassConfig.toArgb(val))
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(true))
                                .build())
                        .option(Option.<Color>createBuilder()
                                .name(Component.translatable("config.skyrimcompass.color.north"))
                                .binding(CompassConfig.toAwtColor(defaults.northColor),
                                        () -> CompassConfig.toAwtColor(cfg.northColor),
                                        val -> cfg.northColor = CompassConfig.toArgb(val))
                                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(true))
                                .build())
                        .build())
                .save(CompassConfig::save)
                .build()
                .generateScreen(parent);
    }
}
