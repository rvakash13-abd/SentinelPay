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

        // 🔥 REQUIRED FOR MPAndroidChart
        maven("https://jitpack.io")
    }
}

rootProject.name = "DevHoursApp"
include(":app")