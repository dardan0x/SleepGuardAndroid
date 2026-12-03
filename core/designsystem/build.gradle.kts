plugins {
    alias(libs.plugins.sleepguard.android.library)
    alias(libs.plugins.sleepguard.android.compose)
}

// The theme built from a brand's palette, spacing and shape tokens, and the
// components screens share. Knows no domain type: components take values.
android {
    namespace = "com.dardan.sleepguard.core.designsystem"
}
