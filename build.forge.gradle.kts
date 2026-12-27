plugins {
    id("java-library")
    id("net.neoforged.moddev.legacyforge")
}

// Legacy Forge buildscript (intended for Minecraft 1.20.1 where YACL publishes Forge builds).
val mcVersion = stonecutter.current.version
val targetJava = 17

version = "${property("mod_version")}+$mcVersion-forge"
group = property("maven_group") as String

base {
    archivesName.set(property("archives_base_name") as String)
}

repositories {
    maven("https://maven.isxander.dev/releases") { name = "IsXander" }
    exclusiveContent {
        forRepository {
            maven("https://api.modrinth.com/maven") { name = "Modrinth" }
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
}

legacyForge {
    version = property("forge_version") as String

    mods {
        create(property("mod_id") as String) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        create("client") {
            client()
            gameDirectory.set(rootProject.file("run/forge-$mcVersion"))
        }
    }
}

dependencies {
    modImplementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}")
}

sourceSets {
    main {
        java {
            exclude("**/fabric/**")
            exclude("**/neoforge/**")
        }
    }
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod_version"),
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to project.property("minecraft_version_range"),
        "forge_version_range" to project.property("forge_version_range"),
        "loader_version_range" to project.property("loader_version_range"),
        "mod_id" to project.property("mod_id"),
        "mod_name" to project.property("mod_name"),
        "mod_authors" to project.property("mod_authors"),
        "mod_license" to project.property("mod_license"),
        "mod_description" to project.property("mod_description"),
    )
    inputs.properties(props)

    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")

    filesMatching("META-INF/mods.toml") {
        expand(props)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(targetJava)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(targetJava))
    }
    withSourcesJar()
}

tasks.jar {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_${project.property("archives_base_name")}" }
    }
}
