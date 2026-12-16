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
        // Necessario para a biblioteca openWakeWord Android
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "AURA"
include(":app")
