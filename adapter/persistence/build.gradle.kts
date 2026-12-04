plugins {
    alias(libs.plugins.sleepguard.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
}

android {
    namespace = "com.dardan.sleepguard.adapter.persistence"
}

room3 {
    // Checked in: every schema change is reviewed and gets a migration test.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(projects.core.domain)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite.framework)
    ksp(libs.androidx.room3.compiler)

    testImplementation(projects.core.testing)
}
