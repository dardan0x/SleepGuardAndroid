package sleepguard

import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Rules the compiler can't enforce, because the class path allows the call,
 * and the file-length limit, which detekt has no rule for.
 * Most boundaries need no rule here: a Gradle module only sees what it
 * declares, so a feature can't import an adapter at all (ModuleRules.kt).
 *
 * Each rule: which files (a regex on the path relative to the module), what is
 * forbidden in them (a regex on each line), and why.
 */
internal data class SourceRule(val files: String, val forbidden: String, val reason: String) {
    fun encode() = listOf(files, forbidden, reason).joinToString(SEPARATOR)

    companion object {
        const val SEPARATOR = "\u0000"
        fun decode(value: String) = value.split(SEPARATOR).let { SourceRule(it[0], it[1], it[2]) }
    }
}

internal object SourceRules {
    /** Production Kotlin: every source set except the test ones (main, debug, a brand's folder). */
    const val PRODUCTION = "src/(?!test|androidTest)[^/]+/.+\\.kt"
    private const val MAIN = "src/main/.*\\.kt"
    private const val VIEW_MODEL = "src/main/.*ViewModel\\.kt"

    /** Every module's production code. */
    val everywhere = listOf(
        SourceRule(MAIN, "\\bGlobalScope\\b", "No GlobalScope: launch in a scope someone owns (concurrency.md)"),
        SourceRule(MAIN, "\\brunBlocking\\b", "No runBlocking in production code: suspend instead (concurrency.md)"),
        SourceRule(MAIN, "\\bprintln\\(", "No println: production code doesn't print"),
        SourceRule(MAIN, "@Suppress\\(\"UNCHECKED_CAST\"\\)", "No unchecked casts: model the type instead")
    )

    /** Below :app: dispatchers are injected, so tests can replace them. */
    val belowApp = listOf(
        SourceRule(
            MAIN,
            "\\bDispatchers\\.(IO|Default|Unconfined)\\b",
            "Inject a CoroutineDispatcher; only :app chooses Dispatchers (concurrency.md)"
        )
    )

    /** Feature modules: screens draw and forward; the app navigates. */
    val feature = listOf(
        SourceRule(
            VIEW_MODEL,
            "^import androidx\\.compose\\.",
            "A ViewModel has no Compose import (presentation-layer.md)"
        ),
        SourceRule(
            VIEW_MODEL,
            "^import android\\.(content|app|view|widget)\\.",
            "A ViewModel has no Android UI or Context import"
        ),
        SourceRule(
            MAIN,
            "\\bNavController\\b|\\bNavBackStack\\b|startActivity\\(",
            "Features don't navigate: emit an intent (navigation.md)"
        ),
        SourceRule(MAIN, "^import .*\\.adapter\\.", "Features never see adapters"),
        SourceRule(
            MAIN,
            "\\bMutableSharedFlow\\b|\\bChannel<",
            "UI events are state, not event streams (presentation-layer.md)"
        )
    )
}

/** The longest a production Kotlin file may be (coding-standards.md). detekt has no per-file rule. */
internal const val MAX_PRODUCTION_FILE_LINES = 200

/**
 * The violations in one module's sources: every forbidden line, and every
 * production file longer than [maxLines]. [files] maps each path, relative to
 * the module and with `/` separators, to its lines.
 */
internal fun findViolations(files: Map<String, List<String>>, rules: List<SourceRule>, maxLines: Int): List<String> =
    files.toSortedMap().flatMap { (path, lines) ->
        val applicable = rules.filter { Regex(it.files).matches(path) }
        val forbidden = lines.withIndex().flatMap { (index, line) ->
            applicable.filter { Regex(it.forbidden).containsMatchIn(line) }
                .map { "$path:${index + 1}: ${it.reason}\n    ${line.trim()}" }
        }
        val tooLong = if (Regex(SourceRules.PRODUCTION).matches(path) && lines.size > maxLines) {
            listOf(
                "$path: ${lines.size} lines; a production file has at most $maxLines. Split it (coding-standards.md)"
            )
        } else {
            emptyList()
        }
        forbidden + tooLong
    }

@CacheableTask
internal abstract class CheckSourceRulesTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:Input
    abstract val rules: ListProperty<String>

    @get:Input
    abstract val maxLines: Property<Int>

    @get:Input
    abstract val moduleDirectory: Property<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val root = File(moduleDirectory.get())
        val files = sources.files.associate { it.relativeTo(root).invariantSeparatorsPath to it.readLines() }
        val violations = findViolations(files, rules.get().map(SourceRule::decode), maxLines.get())
        report.get().asFile.writeText(violations.joinToString("\n"))
        if (violations.isNotEmpty()) {
            throw GradleException("Source rules violated:\n" + violations.joinToString("\n"))
        }
    }
}

internal fun Project.registerSourceRules(rules: List<SourceRule>) {
    val task = tasks.register("checkSourceRules", CheckSourceRulesTask::class.java) {
        group = "verification"
        description = "Checks this module's sources against the architecture's source rules and file length."
        sources.from(fileTree("src") { include("**/*.kt") })
        this.rules.set(rules.map(SourceRule::encode))
        maxLines.set(MAX_PRODUCTION_FILE_LINES)
        moduleDirectory.set(projectDir.absolutePath)
        report.set(layout.buildDirectory.file("reports/source-rules.txt"))
    }
    tasks.matching { it.name == "check" }.configureEach { dependsOn(task) }
}
