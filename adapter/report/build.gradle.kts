plugins {
    alias(libs.plugins.sleepguard.android.library)
}

android {
    namespace = "com.dardan.sleepguard.adapter.report"
}

dependencies {
    implementation(projects.core.domain)

    testImplementation(projects.core.testing)
}
