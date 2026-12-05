plugins {
    alias(libs.plugins.sleepguard.android.feature)
}

android {
    namespace = "com.dardan.sleepguard.feature.settings"
}

dependencies {
    // Health Connect's access screen, launched for a result.
    implementation(libs.androidx.activity.compose)
}
