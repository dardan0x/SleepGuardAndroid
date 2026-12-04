plugins {
    alias(libs.plugins.sleepguard.android.feature)
}

android {
    namespace = "com.dardan.sleepguard.feature.onboarding"
}

dependencies {
    // The permission prompts on the permission pages.
    implementation(libs.androidx.activity.compose)
}
