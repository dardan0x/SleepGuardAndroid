plugins {
    alias(libs.plugins.sleepguard.android.library)
}

android {
    namespace = "com.dardan.sleepguard.adapter.audio"
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.litert)
    implementation(libs.media3.exoplayer)
}
