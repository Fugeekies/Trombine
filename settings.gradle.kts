rootProject.name = "Trombine"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// One module per layer, under src/.
listOf("domain", "data", "app").forEach { name ->
    include(":$name")
    project(":$name").projectDir = file("src/$name")
}
