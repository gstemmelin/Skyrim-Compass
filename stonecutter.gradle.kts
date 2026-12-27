plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter.active("26.2-fabric") /* [SC] DO NOT EDIT */

stonecutter.parameters {
    val loader = node.metadata.project.substringAfterLast('-')
    constants.match(loader, "fabric", "neoforge", "forge")
    constants["forgelike"] = loader != "fabric"
}

tasks.register("chiseledBuild") {
    group = "project"
    description = "Builds all configured Stonecutter targets."
    dependsOn(subprojects.map { "${it.path}:build" })
}
