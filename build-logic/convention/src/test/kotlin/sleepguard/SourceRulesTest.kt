package sleepguard

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SourceRulesTest {
    private val featureRules = SourceRules.everywhere + SourceRules.belowApp + SourceRules.feature

    private fun violations(path: String, vararg lines: String, rules: List<SourceRule> = featureRules) =
        findViolations(mapOf(path to lines.toList()), rules, MAX_PRODUCTION_FILE_LINES)

    @Test
    fun `clean production code passes`() {
        assertEquals(emptyList(), violations("src/main/kotlin/a/Clean.kt", "package a", "public fun clean(): Int = 1"))
    }

    @Test
    fun `a forbidden line is reported with its file, line and reason`() {
        val found = violations("src/main/kotlin/a/Scope.kt", "package a", "val job = GlobalScope.launch { }")
        assertEquals(1, found.size)
        assertContains(found.single(), "src/main/kotlin/a/Scope.kt:2: No GlobalScope")
    }

    @Test
    fun `tests may do what production code may not`() {
        assertEquals(emptyList(), violations("src/test/kotlin/a/ScopeTest.kt", "runBlocking { }"))
    }

    @Test
    fun `a ViewModel has no Compose import`() {
        val found = violations("src/main/kotlin/a/HistoryViewModel.kt", "import androidx.compose.runtime.State")
        assertContains(found.single(), "A ViewModel has no Compose import")
    }

    @Test
    fun `features do not use event streams`() {
        val found =
            violations("src/main/kotlin/a/HistoryViewModel.kt", "private val events = MutableSharedFlow<Unit>()")
        assertContains(found.single(), "UI events are state")
    }

    @Test
    fun `only the app chooses dispatchers`() {
        val line = "withContext(Dispatchers.IO) { }"
        assertEquals(1, violations("src/main/kotlin/a/Store.kt", line).size)
        assertEquals(emptyList(), violations("src/main/kotlin/a/Store.kt", line, rules = SourceRules.everywhere))
    }

    @Test
    fun `a production file longer than the limit is reported`() {
        val lines = Array(MAX_PRODUCTION_FILE_LINES + 1) { "// line" }
        val found = violations("src/main/kotlin/a/Long.kt", *lines)
        assertContains(found.single(), "src/main/kotlin/a/Long.kt: 201 lines; a production file has at most 200")
    }

    @Test
    fun `a file at the limit passes, in any production source set`() {
        val lines = Array(MAX_PRODUCTION_FILE_LINES) { "// line" }
        assertEquals(emptyList(), violations("src/main/kotlin/a/AtLimit.kt", *lines))
        assertEquals(emptyList(), violations("src/sleepguard/kotlin/a/AtLimit.kt", *lines))
    }

    @Test
    fun `the length limit covers brand source sets but not tests`() {
        val lines = Array(MAX_PRODUCTION_FILE_LINES + 1) { "// line" }
        assertTrue(violations("src/lite/kotlin/a/Brand.kt", *lines).isNotEmpty())
        assertEquals(emptyList(), violations("src/test/kotlin/a/LongTest.kt", *lines))
        assertEquals(emptyList(), violations("src/testLite/kotlin/a/LongTest.kt", *lines))
        assertEquals(emptyList(), violations("src/androidTest/kotlin/a/LongTest.kt", *lines))
    }
}
