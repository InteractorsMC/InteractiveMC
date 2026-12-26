plugins {
    // see https://fabricmc.net/develop/ for new versions
    id("fabric-loom") version "1.16-SNAPSHOT" apply false
    // see https://projects.neoforged.net/neoforged/moddevgradle for new versions
    id("net.neoforged.moddev") version "2.0.148" apply false
    id("multiloader-publish")
}

// The root project creates the GitHub release, each loader project uploads its jar to it
publishMods {
    github {
        accessToken = providers.environmentVariable("GITHUB_TOKEN")
        repository = providers.environmentVariable("GITHUB_REPOSITORY")
        commitish = providers.environmentVariable("GITHUB_SHA")
        tagName = "v${commonMod.version}"
        allowEmptyFiles = true
    }
}
