plugins {
    alias(libs.plugins.sleepguard.android.library)
}

android {
    namespace = "com.dardan.sleepguard.adapter.melodies"
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.media3.exoplayer)

    testImplementation(projects.core.testing)
}
