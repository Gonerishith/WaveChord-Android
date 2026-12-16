pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "WaveChord"
include(":shared")
include(":app")
project(":app").projectDir = file("android/app")
project(":shared").projectDir = file("android/shared")



