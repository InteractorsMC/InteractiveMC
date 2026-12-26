plugins {
    id("multiloader-common")
    id("multiloader-publish")
}

val commonJava = configurations.create("commonJava") {
    isCanBeResolved = true
}
val commonResources = configurations.create("commonResources") {
    isCanBeResolved = true
}

val group = project.group.toString()

dependencies {
    val commonProject = project(":common")
    commonProject.capabilities {
        requireCapability("$group:${commonMod.id}")
    }
    compileOnly(commonProject)

    add("commonJava", project(mapOf("path" to ":common", "configuration" to "commonJava")))
    add("commonResources", project(mapOf("path" to ":common", "configuration" to "commonResources")))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(commonJava)
    source(commonJava)
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(commonResources)
    from(commonResources)
}

tasks.named<Javadoc>("javadoc") {
    dependsOn(commonJava)
    source(commonJava)
}

tasks.named<Jar>("sourcesJar") {
    dependsOn(commonJava)
    from(commonJava)
    dependsOn(commonResources)
    from(commonResources)
}

publishMods {
    val loaderName = when (project.name) {
        "neoforge" -> "NeoForge"
        else -> project.name.replaceFirstChar { it.uppercase() }
    }
    version = "${commonMod.version}+${project.name}"
    displayName = "${commonMod.name} ${commonMod.version} ($loaderName)"
    modLoaders.add(project.name)

    modrinth {
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        projectId = providers.gradleProperty("publish.modrinth")
        minecraftVersions.add(commonMod.dep("minecraft"))
    }
    curseforge {
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        projectId = providers.gradleProperty("publish.curseforge")
        minecraftVersions.add(commonMod.dep("minecraft"))
        javaVersions.add(JavaVersion.toVersion(commonMod.prop("java.version")))
        client = true
        server = true
    }
    github {
        accessToken = providers.environmentVariable("GITHUB_TOKEN")
        parent(rootProject.tasks.named("publishGithub"))
    }
}
