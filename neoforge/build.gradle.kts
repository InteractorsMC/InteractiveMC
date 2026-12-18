plugins {
    id("multiloader-loader")
    id("net.neoforged.moddev")
}

neoForge {
    version = commonMod.dep("neoforge")

    // Automatically enable neoforge AccessTransformers if the file exists
    val at = project(":common").file("src/main/resources/META-INF/accesstransformer.cfg")
    if (at.exists()) {
        accessTransformers.from(at.absolutePath)
    }
    parchment {
        minecraftVersion.set(commonMod.dep("parchment.mc"))
        mappingsVersion.set(commonMod.dep("parchment.version"))
    }
    runs {
        configureEach {
            systemProperty("neoforge.enabledGameTestNamespaces", commonMod.id)
            ideName.set("NeoForge ${name.replaceFirstChar { it.uppercase() }} (${project.path})") // Unify the run config names with fabric
        }
        create("client") {
            client()
        }
        create("server") {
            server()
        }
    }
    mods {
        create(commonMod.id) {
            sourceSet(sourceSets["main"])
        }
    }
}

dependencies {
    // Dependencies
    implementation("org.clwn.interactivity:interactivity-${commonMod.dep("minecraft")}-neoforge:${commonMod.dep("interactivity")}")
    compileOnly("interactorsmc:jolt-jni:${commonMod.dep("jolt_jni")}@jar")

    val midnightlib = "eu.midnightdust:midnightlib:${commonMod.dep("midnightlib")}-neoforge"
    implementation(midnightlib)
    jarJar(midnightlib)

    // VR
    implementation(commonMod.modrinth("visor", "${commonMod.dep("visor")}-neoforge"))

    val lwjglVersion = commonMod.dep("lwjgl")
    "additionalRuntimeClasspath"("org.lwjgl:lwjgl-openxr:$lwjglVersion")
    "additionalRuntimeClasspath"("org.lwjgl:lwjgl-openxr:$lwjglVersion:natives-linux")
    "additionalRuntimeClasspath"("org.lwjgl:lwjgl-openxr:$lwjglVersion:natives-windows")
}
