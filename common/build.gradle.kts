plugins {
    id("multiloader-common")
    id("net.neoforged.moddev")
}

neoForge {
    neoFormVersion = commonMod.dep("neoform")
    // Automatically enable AccessTransformers if the file exists
    val at = file("src/main/resources/META-INF/accesstransformer.cfg")
    if (at.exists()) {
        accessTransformers.from(at.absolutePath)
    }
    parchment {
        minecraftVersion = commonMod.dep("parchment.mc")
        mappingsVersion = commonMod.dep("parchment.version")
    }
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    compileOnly("org.ow2.asm:asm-tree:9.8")
    // fabric and neoforge both bundle mixinextras, so it is safe to use it in common
    compileOnly("io.github.llamalad7:mixinextras-common:${commonMod.dep("mixinextras")}")
    annotationProcessor("io.github.llamalad7:mixinextras-common:${commonMod.dep("mixinextras")}")

    // Dependencies
    // Common is compiled against Mojang mappings, so it uses the dev (named) jar of Interactivity.
    // todo: replace with the Modrinth artifact once it is available
    compileOnly(files(rootProject.file("libs/interactivity-fabric-${commonMod.dep("minecraft")}-${commonMod.dep("interactivity")}-dev.jar")))
    compileOnly("interactorsmc:jolt-jni:${commonMod.dep("jolt_jni")}@jar")

    val midnightlib = "eu.midnightdust:midnightlib:${commonMod.dep("midnightlib")}-fabric"
    compileOnly(midnightlib)

    // VR
    // NeoForge jars use Mojang mappings, so they can be used in common. Visor is Fabric only, see fabric module.
    compileOnly(commonMod.modrinth("vivecraft", "${commonMod.dep("vivecraft")}-neoforge"))
}

val commonJava by configurations.creating {
    isCanBeResolved = false
    isCanBeConsumed = true
}

val commonResources by configurations.creating {
    isCanBeResolved = false
    isCanBeConsumed = true
}

artifacts {
    add("commonJava", sourceSets["main"].java.sourceDirectories.singleFile)
    add("commonResources", sourceSets["main"].resources.sourceDirectories.singleFile)
}
