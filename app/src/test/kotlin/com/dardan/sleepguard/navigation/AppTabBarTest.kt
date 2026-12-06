package com.dardan.sleepguard.navigation

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import com.dardan.sleepguard.TestApplication
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The largest text size on the smallest phone: four whole labels, all the same size. */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, qualifiers = "w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppTabBarTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `with the largest text every label stays whole, and all share one size`() {
        RuntimeEnvironment.setFontScale(2f)
        compose.setContent { SleepGuardTheme(SleepGuardPalette) { AppTabBar(Tab.entries, Tab.STATISTICS) {} } }

        val layouts = listOf("Statistics", "Sessions", "Learn", "Settings").map { label ->
            val layout = mutableListOf<TextLayoutResult>()
            val node = compose.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode()
            check(node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layout) == true)
            // The text ends inside its box. (hasVisualOverflow compares the box with the paragraph, which
            // is laid out wider than its text when it doesn't wrap.)
            layout.single().also { assertTrue(it.lineCount == 1 && it.getLineRight(0) <= it.size.width, label) }
        }
        assertEquals(1, layouts.map { it.layoutInput.style.fontSize }.distinct().size)
    }
}
