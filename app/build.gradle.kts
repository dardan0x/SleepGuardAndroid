plugins {
    alias(libs.plugins.sleepguard.android.application)
    alias(libs.plugins.kotlin.serialization)
    // Reads each brand's app/src/<brand>/google-services.json (ADR 0017).
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.dardan.sleepguard"

    defaultConfig {
        applicationId = "com.dardan.sleepguard"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures.buildConfig = true

    // White-label: one entry per brand (docs/architecture/brands.md). A brand is
    // this entry plus its folder, app/src/<brand>/. Build-time identity lives here;
    // runtime differences live in the folder's BrandConfiguration.
    flavorDimensions += "brand"
    productFlavors {
        create("sleepguard") {
            dimension = "brand"
            manifestPlaceholders["deepLinkScheme"] = "sleepguard"
            buildConfigField("String", "DEEP_LINK_SCHEME", "\"sleepguard\"")
        }
        create("lite") {
            dimension = "brand"
            applicationIdSuffix = ".lite"
            manifestPlaceholders["deepLinkScheme"] = "sleepguardlite"
            buildConfigField("String", "DEEP_LINK_SCHEME", "\"sleepguardlite\"")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed with the debug key until a release key exists (outstanding decision).
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

// Until the owner adds each brand's google-services.json, a brand builds without Firebase and runs
// on its built-in remote config values (RemoteConfigAdapters).
googleServices {
    missingGoogleServicesStrategy =
        com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy.WARN
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.designsystem)
    implementation(projects.adapter.persistence)
    implementation(projects.adapter.audio)
    implementation(projects.adapter.report)
    implementation(projects.adapter.remoteconfig)
    // A capability: only the brands that have Health Connect link it (brands.md).
    "sleepguardImplementation"(projects.adapter.health)
    // The Snore Interrupter: its player and sound files, only in the brands that have it.
    "sleepguardImplementation"(projects.adapter.melodies)
    implementation(projects.feature.history)
    implementation(projects.feature.nightdetail)
    implementation(projects.feature.statistics)
    implementation(projects.feature.recording)
    implementation(projects.feature.settings)
    implementation(projects.feature.profile)
    implementation(projects.feature.briefing)
    implementation(projects.feature.learn)
    implementation(projects.feature.update)
    implementation(projects.feature.onboarding)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)

    testImplementation(projects.core.testing)
}
