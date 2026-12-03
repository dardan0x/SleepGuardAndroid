package sleepguard

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

// One plugin per kind of module: JVM library, Android library, feature, application.
// A module's build file applies exactly one (plus `sleepguard.android.compose` for an
// Android library that draws), so its kind, its rules and its tooling come together.

/** Pure Kotlin on the JVM: `:core:domain`, `:core:testing`. No Android, no framework. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        extensions.configure<org.gradle.api.plugins.JavaPluginExtension> {
            sourceCompatibility = org.gradle.api.JavaVersion.VERSION_17
            targetCompatibility = org.gradle.api.JavaVersion.VERSION_17
        }
        configureKotlin(explicitApi = true)
        addUnitTestDependencies()
        configureQuality()
        enforceModuleBoundaries()
        registerSourceRules(SourceRules.everywhere + SourceRules.belowApp)
    }
}

/** An Android library without UI: adapters. */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        configureAndroidLibrary()
        configureKotlin(explicitApi = true)
        addUnitTestDependencies()
        dependencies {
            add("testImplementation", libs.library("robolectric"))
            add("testImplementation", libs.library("androidx-test-core"))
            add("testImplementation", libs.library("androidx-test-ext-junit"))
        }
        configureQuality()
        enforceModuleBoundaries()
        registerSourceRules(SourceRules.everywhere + SourceRules.belowApp)
    }
}

/** Adds Compose to an Android library or the app. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.withPlugin("com.android.library") {
            extensions.configure<LibraryExtension> { buildFeatures.compose = true }
        }
        pluginManager.withPlugin("com.android.application") {
            extensions.configure<ApplicationExtension> { buildFeatures.compose = true }
        }
        dependencies {
            val bom = platform(libs.library("androidx-compose-bom"))
            add("implementation", bom)
            add("testImplementation", bom)
            add("implementation", libs.library("androidx-compose-ui"))
            add("implementation", libs.library("androidx-compose-material3"))
            add("implementation", libs.library("androidx-compose-ui-tooling-preview"))
            add("debugImplementation", libs.library("androidx-compose-ui-tooling"))
            // Hosts createComposeRule()'s activity in Robolectric tests; debug builds only.
            add("debugImplementation", libs.library("androidx-compose-ui-test-manifest"))
            add("testImplementation", libs.library("androidx-compose-ui-test-junit4"))
        }
    }
}

/**
 * A feature: screens, their ViewModels and UI state. Knows the domain and the
 * design system, never an adapter, another feature or the app (navigation.md).
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("sleepguard.android.compose")
        configureAndroidLibrary()
        configureKotlin(explicitApi = true)
        addUnitTestDependencies()
        dependencies {
            add("implementation", project(":core:domain"))
            add("implementation", project(":core:designsystem"))
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("testImplementation", project(":core:testing"))
            add("testImplementation", libs.library("robolectric"))
            add("testImplementation", libs.library("androidx-test-ext-junit"))
        }
        configureQuality()
        enforceModuleBoundaries()
        registerSourceRules(SourceRules.everywhere + SourceRules.belowApp + SourceRules.feature)
    }
}

/** The app: the composition root, navigation and the brands. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("sleepguard.android.compose")
        configureAndroidApplication()
        configureKotlin(explicitApi = false)
        addUnitTestDependencies()
        dependencies {
            add("testImplementation", libs.library("robolectric"))
            add("testImplementation", libs.library("androidx-test-ext-junit"))
        }
        configureQuality()
        enforceModuleBoundaries()
        registerSourceRules(SourceRules.everywhere)
    }
}
