buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("com.android.application") version "8.7.3" apply false
    id("com.android.library") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.1.0" apply false
    id("com.google.devtools.ksp") version "2.1.0-1.0.29" apply false
    id("com.google.dagger.hilt.android") version "2.53.1" apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

extra["compileSdkVersion"] = 37
extra["minSdkVersion"] = 26
extra["targetSdkVersion"] = 37
extra["androidxActivityVersion"] = "1.13.0"
extra["androidxAppCompatVersion"] = "1.8.0"
extra["androidxCoordinatorLayoutVersion"] = "1.3.0"
extra["androidxCoreVersion"] = "1.19.1"
extra["androidxFragmentVersion"] = "1.9.1"
extra["androidxWebkitVersion"] = "1.17.1"
extra["junitVersion"] = "4.13.2"
extra["androidxJunitVersion"] = "1.3.0"
extra["androidxEspressoCoreVersion"] = "3.7.0"
