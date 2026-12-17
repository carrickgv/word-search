package app.wordsafari.game

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sign

data class Cell(val r: Int, val c: Int)

enum class Direction(val dr: Int, val dc: Int) {
    E(0, 1), S(1, 0), SE(1, 1), NE(-1, 1),
    W(0, -1), N(-1, 0), NW(-1, -1), SW(1, -1);
}

enum class Difficulty(
    val label: String,
    val size: Int,
    val wordCount: Int,
    val directions: List<Direction>,
    val decoys: Boolean,
    /** Target time in seconds for a 3-star solve. */
    val parSeconds: Int,
    val blurb: String,
) {
    EASY("Easy", 8, 6, listOf(Direction.E, Direction.S), false, 120, "8×8 · across & down"),
    MEDIUM("Medium", 10, 9, listOf(Direction.E, Direction.S, Direction.SE, Direction.NE), false, 240, "10×10 · adds diagonals"),
    HARD("Hard", 12, 12, Direction.entries, true, 420, "12×12 · words run backwards"),
    EXPERT("Expert", 15, 16, Direction.entries, true, 660, "15×15 · decoys everywhere"),
}

/** A straight line between two cells, as drawn by the player. */
data class Selection(val start: Cell, val end: Cell) {
    private val rowDelta get() = end.r - start.r
    private val colDelta get() = end.c - start.c

    val isLine: Boolean
        get() = rowDelta == 0 || colDelta == 0 || abs(rowDelta) == abs(colDelta)

    fun cells(): List<Cell> {
        if (!isLine) return emptyList()
        val n = max(abs(rowDelta), abs(colDelta))
        val dr = rowDelta.sign
        val dc = colDelta.sign
        return (0..n).map { Cell(start.r + dr * it, start.c + dc * it) }
    }
}

data class PlacedWord(
    /** Letters as they appear in the grid (A–Z only). */
    val text: String,
    /** Human friendly label for the word list, e.g. "Polar Bear". */
    val display: String,
    val start: Cell,
    val dir: Direction,
) {
    val end: Cell get() = Cell(start.r + dir.dr * (text.length - 1), start.c + dir.dc * (text.length - 1))
    fun cells(): List<Cell> = text.indices.map { Cell(start.r + dir.dr * it, start.c + dir.dc * it) }
}

data class Puzzle(
    val title: String,
    val categoryId: String,
    val emoji: String,
    val difficulty: Difficulty,
    val size: Int,
    val grid: List<String>,
    val words: List<PlacedWord>,
    val seed: Long,
    /** ISO date (yyyy-MM-dd) when this is a daily challenge. */
    val dailyDate: String? = null,
    /** Id of the user-made puzzle this came from. */
    val customId: String? = null,
) {
    fun letterAt(cell: Cell): Char = grid[cell.r][cell.c]
}

data class FoundWord(val index: Int, val selection: Selection, val colorIndex: Int)

data class GameState(
    val puzzle: Puzzle,
    val found: List<FoundWord> = emptyList(),
    val elapsed: Int = 0,
    val hinted: Set<Int> = emptySet(),
    val hintsUsed: Int = 0,
    val paused: Boolean = false,
    val completed: Boolean = false,
    val lastFoundIndex: Int? = null,
) {
    val foundIndices: Set<Int> get() = found.mapTo(HashSet()) { it.index }
    val remaining: Int get() = puzzle.words.size - found.size
}

/** Result of matching a player's selection against the puzzle. */
object Matcher {
    fun match(state: GameState, selection: Selection): Int? {
        val cells = selection.cells()
        if (cells.size < 2) return null
        val text = cells.map { state.puzzle.letterAt(it) }.joinToString("")
        val reversed = text.reversed()
        val found = state.foundIndices
        val words = state.puzzle.words
        // Prefer the exact placement, then any unfound word with the same spelling
        // (catches the rare accidental duplicate created by filler letters).
        words.forEachIndexed { i, w ->
            if (i !in found) {
                val wc = w.cells()
                if (wc == cells || wc.reversed() == cells) return i
            }
        }
        words.forEachIndexed { i, w ->
            if (i !in found && (w.text == text || w.text == reversed)) return i
        }
        return null
    }
}
