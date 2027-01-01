pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}

rootProject.name = "homegrown"

// :core is the rule set — pure Kotlin, builds and tests anywhere.
include(":core")

// :papacti needs an Android SDK. Applying the Android plugin without one fails
// configuration for EVERY project in the build, which would make even :core
// untestable on a machine that has no SDK. So :papacti joins the build only where
// an SDK exists: CI runners (ANDROID_HOME is preset) and any dev machine with
// a local.properties pointing at one.
val hasAndroidSdk = System.getenv("ANDROID_HOME") != null ||
    System.getenv("ANDROID_SDK_ROOT") != null ||
    file("local.properties").exists()

// Gradle 9 refuses to configure a project whose directory does not exist, so the
// module has to be on disk as well as the SDK being present.
val papactiModuleExists = file("papacti/build.gradle.kts").exists()

when {
    // :ui is the Android library every app shares, so it needs the SDK too.
    hasAndroidSdk && papactiModuleExists -> include(":ui", ":papacti", ":habits", ":motor", ":cut")
    !papactiModuleExists -> logger.lifecycle("No papacti/ module yet — building :core only.")
    else -> logger.lifecycle("No Android SDK found — building :core only. See docs/BUILDING.md.")
}
