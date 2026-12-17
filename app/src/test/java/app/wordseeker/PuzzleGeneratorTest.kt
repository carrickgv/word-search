package app.wordseeker

import app.wordseeker.data.WordBank
import app.wordseeker.game.Cell
import app.wordseeker.game.Difficulty
import app.wordseeker.game.Direction
import app.wordseeker.game.GameState
import app.wordseeker.game.Matcher
import app.wordseeker.game.PuzzleGenerator
import app.wordseeker.game.Selection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PuzzleGeneratorTest {

    @Test
    fun everyCategoryAndDifficultyProducesAFullValidPuzzle() {
        for (cat in WordBank.categories) for (d in Difficulty.entries) for (seed in 1L..5L) {
            val p = PuzzleGenerator.generate(cat.name, cat.id, cat.emoji, cat.words, d, seed * 7919 + d.ordinal)
            assertEquals("${cat.id}/$d", d.wordCount, p.words.size)
            assertEquals(d.size, p.grid.size)
            p.grid.forEach { row ->
                assertEquals(d.size, row.length)
                assertTrue(row.all { it in 'A'..'Z' })
            }
            p.words.forEach { w ->
                assertTrue("${w.text} uses disallowed ${w.dir}", w.dir in d.directions)
                val spelled = w.cells().joinToString("") { p.letterAt(it).toString() }
                assertEquals(w.text, spelled)
            }
        }
    }

    @Test
    fun dailyPuzzleIsDeterministic() {
        val date = LocalDate.of(2026, 12, 17)
        assertEquals(WordBank.daily(date), WordBank.daily(date))
    }

    @Test
    fun matcherAcceptsForwardAndBackwardSelections() {
        val cat = WordBank.categories.first()
        val p = PuzzleGenerator.generate(cat.name, cat.id, cat.emoji, cat.words, Difficulty.HARD, 42)
        val state = GameState(p)
        val w = p.words.first()
        assertEquals(0, Matcher.match(state, Selection(w.start, w.end)))
        assertEquals(0, Matcher.match(state, Selection(w.end, w.start)))
        assertNull(Matcher.match(state, Selection(Cell(0, 0), Cell(0, 0))))
    }

    @Test
    fun customWordsAreNormalised() {
        val p = PuzzleGenerator.generate(
            "Test", "custom", "x", listOf("crème brûlée", "ice-cream", "pie"), Difficulty.EASY, 1,
            sizeOverride = 12, wordCountOverride = 3,
        )
        assertEquals(setOf("CREMEBRULEE", "ICECREAM", "PIE"), p.words.map { it.text }.toSet())
        assertNotNull(p.words.firstOrNull { it.display == "Crème Brûlée" })
        assertTrue(p.words.all { it.dir == Direction.E || it.dir == Direction.S })
    }

    @Test
    fun selectionCellsFollowStraightLines() {
        assertEquals(4, Selection(Cell(0, 0), Cell(3, 3)).cells().size)
        assertTrue(Selection(Cell(0, 0), Cell(1, 2)).cells().isEmpty())
    }
}
