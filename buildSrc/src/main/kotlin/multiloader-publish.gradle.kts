plugins {
    id("me.modmuss50.mod-publish-plugin")
}

// Release metadata shared by the GitHub release (root) and the per-loader uploads
publishMods {
    val modVersion = commonMod.version.lowercase()
    type = when {
        "alpha" in modVersion || "snapshot" in modVersion -> ALPHA
        "beta" in modVersion || "rc" in modVersion -> BETA
        else -> STABLE
    }
    // The `## <version>` section of CHANGELOG.md, empty if there is none
    val heading = "## ${commonMod.version}"
    changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG.md")).asText.map { text ->
        text.lines()
            .dropWhile { it.trim() != heading }
            .drop(1)
            .takeWhile { !it.startsWith("## ") }
            .joinToString("\n")
            .trim()
    }.orElse("")
    version = commonMod.version
    displayName = "${commonMod.name} ${commonMod.version}"
}
