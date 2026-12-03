import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "sleepguard.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    // compileOnly: the root build puts these plugins on the classpath (apply false),
    // so every module and these conventions see one copy of each.
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
    compileOnly(libs.spotless.gradlePlugin)

    // The rule tables and the source checker are plain Kotlin, tested without Gradle.
    testImplementation(libs.kotlin.test.junit)
}

gradlePlugin {
    plugins {
        register("jvmLibrary") {
            id = "sleepguard.jvm.library"
            implementationClass = "sleepguard.JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "sleepguard.android.library"
            implementationClass = "sleepguard.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "sleepguard.android.compose"
            implementationClass = "sleepguard.AndroidComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "sleepguard.android.feature"
            implementationClass = "sleepguard.AndroidFeatureConventionPlugin"
        }
        register("androidApplication") {
            id = "sleepguard.android.application"
            implementationClass = "sleepguard.AndroidApplicationConventionPlugin"
        }
    }
}
