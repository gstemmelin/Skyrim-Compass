package com.skyrimcompass.platform;

//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else {
/*import net.neoforged.fml.loading.FMLPaths;
*///?}

import java.nio.file.Path;

/**
 * Loader-specific helper methods abstracted via Stonecutter preprocessor directives.
 */
public final class PlatformHelper {
    private PlatformHelper() {}

    public static Path getConfigDir() {
        //? if fabric {
        return FabricLoader.getInstance().getConfigDir();
        //?} elif neoforge {
        /*return FMLPaths.CONFIGDIR.get();
        *///?} else {
        /*return FMLPaths.CONFIGDIR.get();
        *///?}
    }
}
