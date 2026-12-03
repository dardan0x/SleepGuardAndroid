plugins {
    alias(libs.plugins.sleepguard.android.feature)
}

android {
    namespace = "com.dardan.sleepguard.feature.recording"
}

dependencies {
    // The permission prompt on the prestart.
    implementation(libs.androidx.activity.compose)
}
