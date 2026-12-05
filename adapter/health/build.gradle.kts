plugins {
    alias(libs.plugins.sleepguard.android.library)
}

android {
    namespace = "com.dardan.sleepguard.adapter.health"
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.androidx.health.connect.client)

    testImplementation(projects.core.testing)
}
