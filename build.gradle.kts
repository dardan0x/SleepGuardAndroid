// Plugins are declared here once (apply false) so every module resolves them from
// the same class loader. Module build files apply the convention plugins instead.
plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.spotless)
}

// The build code itself: formatted like the modules, and its tests run with every `check`.
spotless {
    kotlin {
        target("build-logic/convention/src/**/*.kt")
        ktlint(libs.versions.ktlint.get())
    }
    kotlinGradle {
        target("*.gradle.kts", "build-logic/settings.gradle.kts", "build-logic/convention/build.gradle.kts")
        ktlint(libs.versions.ktlint.get())
    }
}

tasks.named("check") {
    dependsOn(gradle.includedBuild("build-logic").task(":convention:check"))
}
