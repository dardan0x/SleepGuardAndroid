plugins {
    alias(libs.plugins.sleepguard.jvm.library)
}

// Fakes for every port, port contracts, fixtures and the main-dispatcher rule.
// Consumed only by test source sets (ModuleRules.kt).
dependencies {
    api(projects.core.domain)
    api(libs.junit4)
    api(libs.kotlin.test.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
}
