package sleepguard

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.diffplug.gradle.spotless.SpotlessExtension
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinBaseExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(alias: String): String = findVersion(alias).get().requiredVersion

internal fun VersionCatalog.library(alias: String) = findLibrary(alias).get()

/** Kotlin settings shared by JVM and Android modules. */
internal fun Project.configureKotlin(explicitApi: Boolean) {
    extensions.configure<KotlinBaseExtension>("kotlin") {
        if (explicitApi && this is KotlinProjectExtension) explicitApi()
    }
    tasks.withType(KotlinJvmCompile::class.java).configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            allWarningsAsErrors.set(true)
            freeCompilerArgs.add("-Xjsr305=strict")
        }
    }
}

internal fun Project.configureAndroidLibrary() {
    extensions.configure<LibraryExtension> {
        compileSdk {
            version = release(libs.version("androidCompileSdk").toInt()) {
                minorApiLevel = libs.version("androidCompileSdkMinor").toInt()
            }
        }
        defaultConfig.minSdk = libs.version("androidMinSdk").toInt()
        compileOptions.sourceCompatibility = JavaVersion.VERSION_17
        compileOptions.targetCompatibility = JavaVersion.VERSION_17
        // Robolectric runs the SDK named here (else compileSdk's, which it may not have
        // yet): the app's target, as in the app's own tests. Android 16 and later need
        // Java 21, which the build runs on (gradle/gradle-daemon-jvm.properties).
        testOptions.targetSdk = libs.version("androidTargetSdk").toInt()
        testOptions.unitTests.isIncludeAndroidResources = true
        lint.configureLint()
    }
}

internal fun Project.configureAndroidApplication() {
    extensions.configure<ApplicationExtension> {
        compileSdk {
            version = release(libs.version("androidCompileSdk").toInt()) {
                minorApiLevel = libs.version("androidCompileSdkMinor").toInt()
            }
        }
        defaultConfig.minSdk = libs.version("androidMinSdk").toInt()
        defaultConfig.targetSdk = libs.version("androidTargetSdk").toInt()
        compileOptions.sourceCompatibility = JavaVersion.VERSION_17
        compileOptions.targetCompatibility = JavaVersion.VERSION_17
        testOptions.unitTests.isIncludeAndroidResources = true
        lint.configureLint()
    }
}

private fun com.android.build.api.dsl.Lint.configureLint() {
    warningsAsErrors = true
    abortOnError = true
    checkDependencies = false
    // New library releases are adopted deliberately (coding-standards.md, "Dependency updates"),
    // not because lint noticed one.
    disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
}

/** JUnit 4 everywhere: Robolectric and Compose's test rule run on it (testing-strategy.md). */
internal fun Project.addUnitTestDependencies() {
    dependencies {
        add("testImplementation", libs.library("junit4"))
        add("testImplementation", libs.library("kotlin-test-junit"))
        add("testImplementation", libs.library("kotlinx-coroutines-test"))
        add("testImplementation", libs.library("turbine"))
    }
}

/** Formatting (ktlint through Spotless) and static analysis (detekt), the same in every module. */
internal fun Project.configureQuality() {
    pluginManager.apply("com.diffplug.spotless")
    extensions.configure<SpotlessExtension> {
        kotlin {
            target("src/**/*.kt")
            ktlint(libs.version("ktlint"))
        }
        kotlinGradle {
            target("*.gradle.kts")
            ktlint(libs.version("ktlint"))
        }
    }

    pluginManager.apply("dev.detekt")
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        parallel.set(true)
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        source.setFrom("src/main/kotlin", "src/test/kotlin", "src/debug/kotlin", "src/release/kotlin")
    }
    tasks.matching { it.name == "check" }.configureEach {
        dependsOn("spotlessCheck")
    }
}
