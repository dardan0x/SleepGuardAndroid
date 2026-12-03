package sleepguard

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import org.gradle.api.GradleException

class ModuleRulesTest {
    @Test
    fun `allowed dependencies pass`() {
        ModuleRules.check(":core:testing", ":core:domain", inTestConfiguration = false)
        ModuleRules.check(":adapter:persistence", ":core:domain", inTestConfiguration = false)
        ModuleRules.check(":feature:history", ":core:designsystem", inTestConfiguration = false)
        ModuleRules.check(":app", ":feature:nightdetail", inTestConfiguration = false)
        ModuleRules.check(":app", ":adapter:persistence", inTestConfiguration = false)
    }

    @Test
    fun `the domain depends on no module`() {
        val error = assertFailsWith<GradleException> {
            ModuleRules.check(":core:domain", ":core:designsystem", inTestConfiguration = false)
        }
        assertContains(error.message.orEmpty(), ":core:domain may not depend on :core:designsystem")
    }

    @Test
    fun `a feature never sees an adapter, another feature or the app`() {
        listOf(":adapter:persistence", ":feature:nightdetail", ":app").forEach { dependency ->
            assertFailsWith<GradleException> {
                ModuleRules.check(":feature:history", dependency, inTestConfiguration = false)
            }
        }
    }

    @Test
    fun `an adapter never sees another adapter or a feature`() {
        listOf(":adapter:audio", ":feature:history").forEach { dependency ->
            assertFailsWith<GradleException> {
                ModuleRules.check(":adapter:persistence", dependency, inTestConfiguration = false)
            }
        }
    }

    @Test
    fun `the fakes are for tests only`() {
        ModuleRules.check(":feature:history", ":core:testing", inTestConfiguration = true)
        assertFailsWith<GradleException> {
            ModuleRules.check(":feature:history", ":core:testing", inTestConfiguration = false)
        }
    }

    @Test
    fun `a module without a row fails with the way forward`() {
        val error = assertFailsWith<GradleException> {
            ModuleRules.check(":widget", ":core:domain", inTestConfiguration = false)
        }
        assertContains(error.message.orEmpty(), "has no row in build-logic ModuleRules.kt")
    }
}
