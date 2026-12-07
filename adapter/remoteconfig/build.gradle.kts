plugins {
    alias(libs.plugins.sleepguard.android.library)
}

android {
    namespace = "com.dardan.sleepguard.adapter.remoteconfig"
}

dependencies {
    implementation(projects.core.domain)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(projects.core.testing)
}
