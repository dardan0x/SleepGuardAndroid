pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "SleepGuardAndroid"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Every module, by layer (docs/architecture/modularization.md). The allowed
// dependencies between them live in build-logic's ModuleRules.kt. Modules are
// added with their code: :core in F5, :adapter:persistence in F6, :app and the
// first features in F7, :adapter:audio in F9, each later feature with its own.
include(":core:domain")
include(":core:testing")
include(":core:designsystem")
include(":adapter:persistence")
include(":adapter:audio")
include(":adapter:health")
include(":adapter:melodies")
include(":adapter:report")
include(":adapter:remoteconfig")
include(":feature:history")
include(":feature:nightdetail")
include(":feature:statistics")
include(":feature:recording")
include(":feature:onboarding")
include(":feature:settings")
include(":feature:profile")
include(":feature:briefing")
include(":feature:learn")
include(":feature:update")
include(":feature:debugconfig")
include(":app")
