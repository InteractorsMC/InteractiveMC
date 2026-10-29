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
    // Interactivity is not available on Modrinth yet, so the locally built jars are used.
    // Its jar bundles natives and Jolt JNI, but nested jars of file dependencies are not loaded in development,
    // so they are added to the development runtime separately.
    // todo: replace with commonMod.modrinth("LPc4FFrU", "rr7qi7Pj") once the artifact is available
    "modImplementation"(files(rootProject.file("libs/interactivity-fabric-${commonMod.dep("minecraft")}-${commonMod.dep("interactivity")}.jar")))
    "localRuntime"(files(rootProject.file("libs/interactivity-natives-${commonMod.dep("interactivity")}.jar")))
    compileOnly("interactorsmc:jolt-jni:${commonMod.dep("jolt_jni")}@jar")
    "localRuntime"("interactorsmc:jolt-jni:${commonMod.dep("jolt_jni")}@jar")

    val midnightlib = "eu.midnightdust:midnightlib:${commonMod.dep("midnightlib")}-fabric"
    "modImplementation"(midnightlib)
    include(midnightlib)

    "modImplementation"("com.terraformersmc:modmenu:${commonMod.dep("mod_menu")}")

    // VR
    val vivecraft = commonMod.modrinth("vivecraft", "${commonMod.dep("vivecraft")}-fabric")
    val visor = commonMod.modrinth("p5sM2GSi", commonMod.dep("visor.modrinth"))

    "modCompileOnly"(vivecraft)
    "modCompileOnly"(visor)

    when (commonMod.prop("current_vr_mod")) {
        "vivecraft" -> "modRuntimeOnly"(vivecraft)
        "visor" -> "modRuntimeOnly"(visor)
    }

    val lwjglVersion = commonMod.dep("lwjgl")
    runtimeOnly("org.lwjgl:lwjgl-openvr:$lwjglVersion")
    runtimeOnly("org.lwjgl:lwjgl-openvr:$lwjglVersion:natives-linux")
    runtimeOnly("org.lwjgl:lwjgl-openvr:$lwjglVersion:natives-macos")
    runtimeOnly("org.lwjgl:lwjgl-openvr:$lwjglVersion:natives-windows")

    runtimeOnly("com.illposed.osc:javaosc-core:0.9")
    runtimeOnly("com.github.bhaptics:tact-java:0.1.4")
    runtimeOnly("org.java-websocket:Java-WebSocket:1.5.1")

    runtimeOnly("com.electronwill.night-config:toml:3.6.6")
    runtimeOnly("com.electronwill.night-config:core:3.6.6")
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
