package sleepguard

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency

/**
 * Which project may depend on which: the dependency rule of
 * docs/architecture/modularization.md, as code. Every convention plugin calls
 * [enforceModuleBoundaries], so a forbidden `implementation(projects.…)` fails
 * the build while it is being configured, with the rule in the message.
 *
 * A new module must match a row here, or the build fails: adding a kind of
 * module is an architectural decision (write an ADR), not a side effect.
 */
internal object ModuleRules {
    private data class Rule(val module: Regex, val mayDependOn: List<Regex>)

    private fun rule(module: String, vararg mayDependOn: String) = Rule(Regex(module), mayDependOn.map(::Regex))

    private val rules = listOf(
        rule(":core:domain"),
        rule(":core:testing", ":core:domain"),
        rule(":core:designsystem"),
        rule(":adapter:.+", ":core:domain"),
        rule(":feature:.+", ":core:domain", ":core:designsystem"),
        rule(":app", ":core:domain", ":core:designsystem", ":adapter:.+", ":feature:.+")
    )

    /** Test code may also use the fakes, except in the module the fakes are built on. */
    private val testOnly = listOf(Regex(":core:testing"))

    fun check(module: String, dependency: String, inTestConfiguration: Boolean) {
        val rule = rules.firstOrNull { it.module.matches(module) }
            ?: throw GradleException(
                "$module has no row in build-logic ModuleRules.kt. Decide its layer first " +
                    "(docs/architecture/modularization.md, 'Adding a module')."
            )
        val allowed = rule.mayDependOn + if (inTestConfiguration) testOnly else emptyList()
        if (dependency != module && allowed.none { it.matches(dependency) }) {
            throw GradleException(
                "$module may not depend on $dependency. Allowed: ${allowed.joinToString { it.pattern }}. " +
                    "See docs/architecture/modularization.md."
            )
        }
    }
}

internal fun Project.enforceModuleBoundaries() {
    val module = path
    configurations.configureEach {
        val inTest = name.startsWith("test") || name.startsWith("androidTest") ||
            name.contains("UnitTest") || name.contains("AndroidTest")
        dependencies.withType(ProjectDependency::class.java).configureEach {
            ModuleRules.check(module, path, inTest)
        }
    }
}
