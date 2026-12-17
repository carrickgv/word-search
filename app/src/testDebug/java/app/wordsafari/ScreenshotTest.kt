package app.wordsafari

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.click
import androidx.lifecycle.ViewModelProvider
import app.wordsafari.data.WordBank
import app.wordsafari.game.Selection
import app.wordsafari.ui.AppViewModel
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Drives the real app on the JVM: plays through a puzzle with genuine swipe and tap gestures and
 * captures each screen. Run with `./gradlew testDebugUnitTest`; images land in app/build/screenshots.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h860dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val vm: AppViewModel get() = ViewModelProvider(rule.activity)[AppViewModel::class.java]

    private fun shot(name: String) {
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    /** Drags across a word on the grid using real touch input. */
    private fun swipeWord(index: Int) {
        val p = vm.game!!.puzzle
        val w = p.words[index]
        val grid = rule.onNodeWithContentDescription("Word search grid", substring = true)
        grid.performTouchInput {
            val cell = width.toFloat() / p.size
            fun center(r: Int, c: Int) = Offset((c + 0.5f) * cell, (r + 0.5f) * cell)
            swipe(center(w.start.r, w.start.c), center(w.end.r, w.end.c), durationMillis = 400)
        }
        rule.waitForIdle()
    }

    /** Selects a word with the tap-first-then-last-letter mode. */
    private fun tapWord(index: Int) {
        val p = vm.game!!.puzzle
        val w = p.words[index]
        val grid = rule.onNodeWithContentDescription("Word search grid", substring = true)
        grid.performTouchInput {
            val cell = width.toFloat() / p.size
            click(Offset((w.start.c + 0.5f) * cell, (w.start.r + 0.5f) * cell))
        }
        rule.waitForIdle()
        grid.performTouchInput {
            val cell = width.toFloat() / p.size
            click(Offset((w.end.c + 0.5f) * cell, (w.end.r + 0.5f) * cell))
        }
        rule.waitForIdle()
    }

    @Test
    fun playThroughTheApp() {
        shot("01_onboarding")
        rule.onNodeWithText("Let's play").performClick()
        shot("02_home")

        rule.onNodeWithText("Themes").performScrollTo().performClick()
        shot("03_themes")

        rule.onNodeWithText("Animals").performClick()
        rule.waitForIdle()
        assertNotNull(vm.game)
        shot("04_game_start")

        swipeWord(0)
        assertEquals("swipe should find the word", 1, vm.game!!.found.size)
        tapWord(1)
        assertEquals("tap-tap should find the word", 2, vm.game!!.found.size)
        swipeWord(2)
        rule.onNodeWithText("Hint").performClick()
        rule.waitForIdle()
        assertEquals(1, vm.game!!.hinted.size)
        shot("05_game_progress")

        rule.onNodeWithContentDescription("Pause").performClick()
        shot("06_paused")
        rule.onNodeWithText("Resume").performClick()

        // Finish the rest of the puzzle.
        val g = vm.game!!
        rule.runOnUiThread {
            g.puzzle.words.forEachIndexed { i, w ->
                if (i !in vm.game!!.foundIndices) vm.submit(Selection(w.start, w.end))
            }
        }
        rule.mainClock.advanceTimeBy(900)
        assertTrue(vm.game!!.completed)
        rule.onRoot().captureRoboImage("build/screenshots/07_complete.png")
        assertEquals(1, vm.stats.puzzlesSolved)

        rule.onNodeWithText("Home").performClick()
        shot("08_home_after")

        rule.onNodeWithText("Stats").performScrollTo().performClick()
        shot("09_stats")
        rule.runOnUiThread { vm.back() }

        rule.onNodeWithText("Calendar").performScrollTo().performClick()
        shot("10_daily")
        rule.runOnUiThread { vm.back() }

        rule.onNodeWithText("Create").performScrollTo().performClick()
        shot("11_create")
        rule.runOnUiThread { vm.back() }

        rule.onNodeWithContentDescription("Settings").performClick()
        shot("12_settings")
    }

    @Test
    fun extraLargeText() {
        rule.runOnUiThread {
            vm.dismissOnboarding()
            vm.updateSettings { copy(textSize = 2, highContrast = true, themeMode = 2, palette = "safari") }
        }
        // Also turn up the phone's own font size, as many older players do.
        org.robolectric.RuntimeEnvironment.setFontScale(1.3f)
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        shot("30_home_xl")
        rule.onNodeWithText("Play Random Theme").performScrollTo()
        shot("30b_home_xl_quickplay")
        rule.onNodeWithContentDescription("Settings").performClick()
        shot("31_settings_xl")
        rule.runOnUiThread { vm.back() }
        rule.runOnUiThread { vm.setDifficulty(app.wordsafari.game.Difficulty.EXPERT) }
        rule.runOnUiThread { vm.startCategory(WordBank.categories.first()) }
        rule.waitForIdle()
        swipeWord(0)
        assertEquals(1, vm.game!!.found.size)
        shot("32_game_xl_expert")
        rule.runOnUiThread { vm.goHome(); vm.setDifficulty(app.wordsafari.game.Difficulty.EASY) }
        rule.runOnUiThread { vm.startCategory(WordBank.categories.first()) }
        swipeWord(0)
        shot("33_game_xl_easy")
    }

    @Test
    fun darkThemeAndDaily() {
        rule.runOnUiThread { vm.dismissOnboarding() }
        rule.runOnUiThread { vm.updateSettings { copy(themeMode = 2, palette = "grape") } }
        shot("20_home_dark")
        rule.onNodeWithText("Play Today's Puzzle").performClick()
        rule.waitForIdle()
        val p = vm.game!!.puzzle
        assertEquals(WordBank.daily(vm.today()).grid, p.grid)
        swipeWord(0)
        swipeWord(p.words.lastIndex)
        shot("21_daily_dark")
        rule.runOnUiThread { vm.goHome() }
        rule.onNodeWithText("Themes").performScrollTo().performClick()
        shot("22_themes_dark")
    }
}
