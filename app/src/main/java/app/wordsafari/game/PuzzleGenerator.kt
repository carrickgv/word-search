package app.wordsafari.game

import java.text.Normalizer
import kotlin.random.Random

object PuzzleGenerator {

    /** Filler letters weighted roughly by English letter frequency. */
    private const val FILLER =
        "EEEEEEEEEEEEAAAAAAAAARRRRRRRIIIIIIIIOOOOOOOOTTTTTTTNNNNNNNSSSSSSLLLLLCCCCUUUUDDDPPPMMMHHHGGBBFFYYWKVXZJQ"

    const val MAX_SIZE = 16

    fun normalize(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).uppercase().filter { it in 'A'..'Z' }

    fun prettify(s: String): String {
        val t = s.trim().replace(Regex("\\s+"), " ")
        val hasUpper = t.any { it.isUpperCase() }
        val hasLower = t.any { it.isLowerCase() }
        if (hasUpper && hasLower) return t
        return t.lowercase().split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
    }

    fun generate(
        title: String,
        categoryId: String,
        emoji: String,
        entries: List<String>,
        difficulty: Difficulty,
        seed: Long,
        dailyDate: String? = null,
        customId: String? = null,
        sizeOverride: Int? = null,
        wordCountOverride: Int? = null,
    ): Puzzle {
        val rnd = Random(seed)
        val size = (sizeOverride ?: difficulty.size).coerceIn(5, MAX_SIZE)
        val target = wordCountOverride ?: difficulty.wordCount
        val grid = Array(size) { CharArray(size) { EMPTY } }

        val candidates = entries
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { normalize(it) }
            .filter { normalize(it).length in 3..size }
            .shuffled(rnd)

        // Avoid pairs where one word hides inside another (CAT / CATFISH) — confusing to find.
        val chosen = mutableListOf<Pair<String, String>>()
        for (entry in candidates) {
            val n = normalize(entry)
            if (chosen.any { it.first.contains(n) || n.contains(it.first) }) continue
            chosen += n to entry
            if (chosen.size >= target * 3) break
        }

        val primary = chosen.take(target).sortedByDescending { it.first.length }
        val extras = chosen.drop(target)
        val overlapChance = if (difficulty.decoys) 0.6f else 0.3f

        val placed = mutableListOf<PlacedWord>()
        for ((text, display) in primary + extras) {
            if (placed.size >= target) break
            val spot = findSpot(grid, text, difficulty.directions, rnd, overlapChance, requireEmpty = false) ?: continue
            write(grid, text, spot.first, spot.second)
            placed += PlacedWord(text, prettify(display), spot.first, spot.second)
        }

        if (difficulty.decoys) {
            // Plant partial words ("ELEPH") so the eye gets tricked, as in tougher puzzle books.
            for (w in placed) {
                val len = (w.text.length / 2 + 1).coerceIn(2, w.text.length - 1)
                val frag = w.text.take(len)
                val spot = findSpot(grid, frag, Direction.entries, rnd, 0f, requireEmpty = true) ?: continue
                write(grid, frag, spot.first, spot.second)
            }
        }

        for (r in 0 until size) for (c in 0 until size) {
            if (grid[r][c] == EMPTY) grid[r][c] = FILLER[rnd.nextInt(FILLER.length)]
        }

        return Puzzle(
            title = title,
            categoryId = categoryId,
            emoji = emoji,
            difficulty = difficulty,
            size = size,
            grid = grid.map { String(it) },
            words = placed.sortedBy { it.display.lowercase() },
            seed = seed,
            dailyDate = dailyDate,
            customId = customId,
        )
    }

    private const val EMPTY = '\u0000'

    private fun write(grid: Array<CharArray>, text: String, start: Cell, dir: Direction) {
        text.forEachIndexed { i, ch -> grid[start.r + dir.dr * i][start.c + dir.dc * i] = ch }
    }

    private fun findSpot(
        grid: Array<CharArray>,
        text: String,
        dirs: List<Direction>,
        rnd: Random,
        overlapChance: Float,
        requireEmpty: Boolean,
    ): Pair<Cell, Direction>? {
        val size = grid.size
        val len = text.length
        val byDir = HashMap<Direction, Pair<MutableList<Cell>, MutableList<Cell>>>()
        for (dir in dirs) {
            val plain = mutableListOf<Cell>()
            val overlapping = mutableListOf<Cell>()
            for (r in 0 until size) for (c in 0 until size) {
                val er = r + dir.dr * (len - 1)
                val ec = c + dir.dc * (len - 1)
                if (er !in 0 until size || ec !in 0 until size) continue
                var ok = true
                var overlaps = 0
                for (i in 0 until len) {
                    val ch = grid[r + dir.dr * i][c + dir.dc * i]
                    if (ch == EMPTY) continue
                    if (requireEmpty || ch != text[i]) { ok = false; break }
                    overlaps++
                }
                if (!ok || overlaps == len) continue
                if (overlaps > 0) overlapping += Cell(r, c) else plain += Cell(r, c)
            }
            if (plain.isNotEmpty() || overlapping.isNotEmpty()) byDir[dir] = plain to overlapping
        }
        if (byDir.isEmpty()) return null
        // Pick the direction first so backwards/diagonal words show up as often as horizontal ones.
        val dir = byDir.keys.toList().sortedBy { it.ordinal }.random(rnd)
        val (plain, overlapping) = byDir.getValue(dir)
        val pool = when {
            overlapping.isNotEmpty() && (plain.isEmpty() || rnd.nextFloat() < overlapChance) -> overlapping
            else -> plain
        }
        return pool.random(rnd) to dir
    }
}
