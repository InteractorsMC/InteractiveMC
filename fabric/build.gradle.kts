plugins {
    id("multiloader-loader")
    id("fabric-loom")
}

dependencies {
    "minecraft"("com.mojang:minecraft:${commonMod.dep("minecraft")}")
    "mappings"(loom.layered {
        officialMojangMappings()
        parchment("org.parchmentmc.data:parchment-${commonMod.dep("parchment.mc")}:${commonMod.dep("parchment.version")}@zip")
    })
    "modImplementation"("net.fabricmc:fabric-loader:${commonMod.dep("fabric_loader")}")
    "modImplementation"("net.fabricmc.fabric-api:fabric-api:${commonMod.dep("fabric_api")}")

    // Dependencies
    "modImplementation"("org.clwn.interactivity:interactivity-${commonMod.dep("minecraft")}-fabric:${commonMod.dep("interactivity")}")
    localRuntime("org.clwn.interactivity:interactivity-natives:${commonMod.dep("interactivity")}")

    val midnightlib = "eu.midnightdust:midnightlib:${commonMod.dep("midnightlib")}-fabric"
    "modImplementation"(midnightlib)
    include(midnightlib)

    "modImplementation"("com.terraformersmc:modmenu:${commonMod.dep("mod_menu")}")

    // VR
    "modImplementation"(commonMod.modrinth("visor", "${commonMod.dep("visor")}-fabric"))

    val lwjglVersion = commonMod.dep("lwjgl")
    runtimeOnly("org.lwjgl:lwjgl-openxr:$lwjglVersion")
    runtimeOnly("org.lwjgl:lwjgl-openxr:$lwjglVersion:natives-linux")
    runtimeOnly("org.lwjgl:lwjgl-openxr:$lwjglVersion:natives-windows")

}

publishMods {
    file = tasks.remapJar.flatMap { it.archiveFile }
    modrinth {
        requires("fabric-api", "interactivity")
        optional("visor")
        embeds("midnightlib")
    }
    curseforge {
        requires("fabric-api", "interactivity")
        optional("visor")
        embeds("midnightlib")
    }
}

loom {
    val aw = project(":common").file("src/main/resources/${commonMod.id}.accesswidener")
    if (aw.exists()) {
        accessWidenerPath.set(aw)
    }
    mixin {
        defaultRefmapName.set("${commonMod.id}.refmap.json")
    }
    runs {
        named("client") {
            client()
            configName = "Fabric Client"
            ideConfigGenerated(true)
            runDir("runs/client")
        }
        named("server") {
            server()
            configName = "Fabric Server"
            ideConfigGenerated(true)
            runDir("runs/server")
        }
    }
}
