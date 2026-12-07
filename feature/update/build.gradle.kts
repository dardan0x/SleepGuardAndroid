plugins {
    alias(libs.plugins.sleepguard.android.feature)
}

android {
    namespace = "com.dardan.sleepguard.feature.update"
}

dependencies {
    // BackHandler: Back puts a recommended update off, and leaves at a required one.
    implementation(libs.androidx.activity.compose)
}
