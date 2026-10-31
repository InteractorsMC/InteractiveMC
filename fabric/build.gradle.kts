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
    "modImplementation"(files(rootProject.file("libs/interactivity-fabric-${commonMod.dep("minecraft")}-${commonMod.dep("interactivity")}.jar")))
    localRuntime(files(rootProject.file("libs/interactivity-natives-${commonMod.dep("interactivity")}.jar")))
    compileOnly("interactorsmc:jolt-jni:${commonMod.dep("jolt_jni")}@jar")
    localRuntime("interactorsmc:jolt-jni:${commonMod.dep("jolt_jni")}@jar")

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
