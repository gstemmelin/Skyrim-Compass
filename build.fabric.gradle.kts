plugins {
    id("java")
    id("net.fabricmc.fabric-loom")
}

val mcVersion = stonecutter.current.version
val isUnobfuscated = stonecutter.eval(mcVersion, ">=26.1")
val targetJava = when {
    stonecutter.eval(mcVersion, ">=26.1") -> 25
    stonecutter.eval(mcVersion, ">=1.20.5") -> 21
    else -> 17
}

version = "${property("mod_version")}+$mcVersion-fabric"
group = property("maven_group") as String

base {
    archivesName.set(property("archives_base_name") as String)
}

repositories {
    maven("https://maven.terraformersmc.com/releases/") { name = "TerraformersMC" }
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

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    if (!isUnobfuscated) {
        add("mappings", loom.officialMojangMappings())
        add("modImplementation", "net.fabricmc:fabric-loader:${property("loader_version")}")
        add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
        add("modImplementation", "com.terraformersmc:modmenu:${property("modmenu_version")}")
        add("modImplementation", "dev.isxander:yet-another-config-lib:${property("yacl_version")}") {
            exclude(group = "net.fabricmc.fabric-api")
        }
    } else {
        implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
        implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
        implementation("com.terraformersmc:modmenu:${property("modmenu_version")}")
        implementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}") {
            exclude(group = "net.fabricmc.fabric-api")
        }
    }
}

sourceSets {
    main {
        java {
            exclude("**/neoforge/**")
            exclude("**/forge/**")
        }
    }
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod_version"),
        "minecraft_version" to mcVersion,
        "java_version" to targetJava.toString(),
        "mod_id" to project.property("mod_id"),
        "mod_name" to project.property("mod_name"),
        "mod_authors" to project.property("mod_authors"),
        "mod_license" to project.property("mod_license"),
        "mod_description" to project.property("mod_description"),
    )
    inputs.properties(props)

    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml")

    filesMatching("fabric.mod.json") {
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
