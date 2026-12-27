pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
    plugins {
        id("net.fabricmc.fabric-loom") version "1.17.1"
        id("net.neoforged.moddev") version "2.0.151"
        id("net.neoforged.moddev.legacyforge") version "2.0.151"
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.10.1"
}

rootProject.name = "skyrim-compass"

stonecutter {
    create(rootProject) {
        fun match(mcVersion: String, vararg loaders: String) {
            for (loader in loaders) {
                version("$mcVersion-$loader", mcVersion).buildscript("build.$loader.gradle.kts")
            }
        }

        // Active targets (Minecraft 26.2 with YACL)
        match("26.2", "fabric", "neoforge")

        // Ready-to-enable targets once JDK 17/21 and version properties are added:
        // Note: YACL publishes Forge builds only for 1.20.1 (1.20.4+ is Fabric + NeoForge only).
        // match("26.1", "fabric", "neoforge")
        // match("1.21.1", "fabric", "neoforge")
        // match("1.20.1", "fabric", "forge")

        vcsVersion = "26.2-fabric"
    }
}
