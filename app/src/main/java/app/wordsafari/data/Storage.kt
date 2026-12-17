package app.wordsafari.data

import android.content.Context
import app.wordsafari.game.Cell
import app.wordsafari.game.Difficulty
import app.wordsafari.game.Direction
import app.wordsafari.game.FoundWord
import app.wordsafari.game.GameState
import app.wordsafari.game.PlacedWord
import app.wordsafari.game.Puzzle
import app.wordsafari.game.Selection
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Settings(
    /** 0 = follow system, 1 = light, 2 = dark */
    val themeMode: Int = 0,
    val palette: String = "safari",
    val haptics: Boolean = true,
    val showTimer: Boolean = true,
    val keepScreenOn: Boolean = true,
    val lastDifficulty: Difficulty = Difficulty.MEDIUM,
    /** 0 = standard, 1 = large, 2 = extra large */
    val textSize: Int = 0,
    val highContrast: Boolean = false,
) {
    /** Multiplier applied on top of the system font scale for all app text. */
    val fontScale: Float get() = when (textSize) { 1 -> 1.2f; 2 -> 1.4f; else -> 1f }

    /** Grid letter height as a fraction of a grid square. */
    val letterFill: Float get() = when (textSize) { 1 -> 0.62f; 2 -> 0.72f; else -> 0.5f }
}

data class DifficultyStats(val solved: Int = 0, val bestTime: Int = 0, val totalTime: Int = 0) {
    val averageTime: Int get() = if (solved == 0) 0 else totalTime / solved
}

data class Stats(
    val perDifficulty: Map<Difficulty, DifficultyStats> = emptyMap(),
    val wordsFound: Int = 0,
    val hintsUsed: Int = 0,
    val perfectGames: Int = 0,
    val categorySolved: Map<String, Int> = emptyMap(),
) {
    val puzzlesSolved: Int get() = perDifficulty.values.sumOf { it.solved }
    val timePlayed: Int get() = perDifficulty.values.sumOf { it.totalTime }
    fun forDifficulty(d: Difficulty) = perDifficulty[d] ?: DifficultyStats()
}

data class DailyRecord(
    /** date -> solve time in seconds, for every daily ever solved (including archive plays). */
    val times: Map<String, Int> = emptyMap(),
    /** Dates solved on the day itself; only these count toward streaks. */
    val onTime: Set<String> = emptySet(),
) {
    fun currentStreak(today: LocalDate): Int {
        var day = if (today.toString() in onTime) today else today.minusDays(1)
        var count = 0
        while (day.toString() in onTime) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    fun bestStreak(): Int {
        val days = onTime.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in days) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            best = maxOf(best, run)
            prev = d
        }
        return best
    }
}

data class CustomPuzzle(
    val id: String,
    val title: String,
    val words: List<String>,
    val difficulty: Difficulty,
    val plays: Int = 0,
)

class Storage(context: Context) {
    private val prefs = context.getSharedPreferences("word_safari", Context.MODE_PRIVATE)

    // ---------- settings ----------
    fun loadSettings(): Settings = Settings(
        themeMode = prefs.getInt("themeMode", 0),
        palette = prefs.getString("palette", "safari") ?: "safari",
        haptics = prefs.getBoolean("haptics", true),
        showTimer = prefs.getBoolean("showTimer", true),
        keepScreenOn = prefs.getBoolean("keepScreenOn", true),
        lastDifficulty = difficultyOf(prefs.getString("lastDifficulty", null)) ?: Difficulty.MEDIUM,
        textSize = prefs.getInt("textSize", 0).coerceIn(0, 2),
        highContrast = prefs.getBoolean("highContrast", false),
    )

    fun saveSettings(s: Settings) {
        prefs.edit()
            .putInt("themeMode", s.themeMode)
            .putString("palette", s.palette)
            .putBoolean("haptics", s.haptics)
            .putBoolean("showTimer", s.showTimer)
            .putBoolean("keepScreenOn", s.keepScreenOn)
            .putString("lastDifficulty", s.lastDifficulty.name)
            .putInt("textSize", s.textSize)
            .putBoolean("highContrast", s.highContrast)
            .apply()
    }

    // ---------- hints ----------
    var hints: Int
        get() = prefs.getInt("hints", STARTING_HINTS)
        set(value) = prefs.edit().putInt("hints", value).apply()

    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) = prefs.edit().putBoolean("onboarded", value).apply()

    // ---------- stats ----------
    fun loadStats(): Stats {
        val raw = prefs.getString("stats", null) ?: return Stats()
        return runCatching {
            val o = JSONObject(raw)
            val per = HashMap<Difficulty, DifficultyStats>()
            o.optJSONObject("per")?.let { p ->
                p.keys().forEach { k ->
                    val d = difficultyOf(k) ?: return@forEach
                    val v = p.getJSONObject(k)
                    per[d] = DifficultyStats(v.optInt("solved"), v.optInt("best"), v.optInt("total"))
                }
            }
            val cats = HashMap<String, Int>()
            o.optJSONObject("cats")?.let { c -> c.keys().forEach { cats[it] = c.optInt(it) } }
            Stats(per, o.optInt("words"), o.optInt("hints"), o.optInt("perfect"), cats)
        }.getOrDefault(Stats())
    }

    fun saveStats(s: Stats) {
        val per = JSONObject()
        s.perDifficulty.forEach { (d, v) ->
            per.put(d.name, JSONObject().put("solved", v.solved).put("best", v.bestTime).put("total", v.totalTime))
        }
        val cats = JSONObject()
        s.categorySolved.forEach { (k, v) -> cats.put(k, v) }
        val o = JSONObject()
            .put("per", per)
            .put("words", s.wordsFound)
            .put("hints", s.hintsUsed)
            .put("perfect", s.perfectGames)
            .put("cats", cats)
        prefs.edit().putString("stats", o.toString()).apply()
    }

    // ---------- daily ----------
    fun loadDaily(): DailyRecord {
        val raw = prefs.getString("daily", null) ?: return DailyRecord()
        return runCatching {
            val o = JSONObject(raw)
            val times = HashMap<String, Int>()
            o.optJSONObject("times")?.let { t -> t.keys().forEach { times[it] = t.optInt(it) } }
            val onTime = HashSet<String>()
            o.optJSONArray("onTime")?.let { a -> for (i in 0 until a.length()) onTime += a.getString(i) }
            DailyRecord(times, onTime)
        }.getOrDefault(DailyRecord())
    }

    fun saveDaily(d: DailyRecord) {
        val times = JSONObject()
        d.times.forEach { (k, v) -> times.put(k, v) }
        val o = JSONObject().put("times", times).put("onTime", JSONArray(d.onTime.toList()))
        prefs.edit().putString("daily", o.toString()).apply()
    }

    // ---------- custom puzzles ----------
    fun loadCustoms(): List<CustomPuzzle> {
        val raw = prefs.getString("customs", null) ?: return emptyList()
        return runCatching {
            val a = JSONArray(raw)
            (0 until a.length()).map { i ->
                val o = a.getJSONObject(i)
                val w = o.getJSONArray("words")
                CustomPuzzle(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    words = (0 until w.length()).map { w.getString(it) },
                    difficulty = difficultyOf(o.optString("difficulty")) ?: Difficulty.MEDIUM,
                    plays = o.optInt("plays"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustoms(list: List<CustomPuzzle>) {
        val a = JSONArray()
        list.forEach {
            a.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("words", JSONArray(it.words))
                    .put("difficulty", it.difficulty.name)
                    .put("plays", it.plays)
            )
        }
        prefs.edit().putString("customs", a.toString()).apply()
    }

    // ---------- in-progress game ----------
    fun saveGame(g: GameState?) {
        if (g == null || g.completed) {
            prefs.edit().remove("game").apply()
            return
        }
        prefs.edit().putString("game", gameToJson(g).toString()).apply()
    }

    fun loadGame(): GameState? {
        val raw = prefs.getString("game", null) ?: return null
        return runCatching { gameFromJson(JSONObject(raw)) }.getOrNull()
    }

    fun resetProgress() {
        prefs.edit().remove("stats").remove("daily").remove("game").putInt("hints", STARTING_HINTS).apply()
    }

    private fun gameToJson(g: GameState): JSONObject {
        val p = g.puzzle
        val words = JSONArray()
        p.words.forEach {
            words.put(
                JSONObject().put("t", it.text).put("d", it.display)
                    .put("r", it.start.r).put("c", it.start.c).put("dir", it.dir.name)
            )
        }
        val puzzle = JSONObject()
            .put("title", p.title)
            .put("cat", p.categoryId)
            .put("emoji", p.emoji)
            .put("diff", p.difficulty.name)
            .put("size", p.size)
            .put("grid", JSONArray(p.grid))
            .put("words", words)
            .put("seed", p.seed)
            .put("daily", p.dailyDate ?: "")
            .put("custom", p.customId ?: "")
        val found = JSONArray()
        g.found.forEach {
            found.put(
                JSONArray(listOf(it.index, it.selection.start.r, it.selection.start.c, it.selection.end.r, it.selection.end.c, it.colorIndex))
            )
        }
        return JSONObject()
            .put("puzzle", puzzle)
            .put("found", found)
            .put("elapsed", g.elapsed)
            .put("hinted", JSONArray(g.hinted.toList()))
            .put("hintsUsed", g.hintsUsed)
    }

    private fun gameFromJson(o: JSONObject): GameState {
        val p = o.getJSONObject("puzzle")
        val gridA = p.getJSONArray("grid")
        val wordsA = p.getJSONArray("words")
        val puzzle = Puzzle(
            title = p.getString("title"),
            categoryId = p.getString("cat"),
            emoji = p.optString("emoji", "🔤"),
            difficulty = difficultyOf(p.getString("diff")) ?: Difficulty.MEDIUM,
            size = p.getInt("size"),
            grid = (0 until gridA.length()).map { gridA.getString(it) },
            words = (0 until wordsA.length()).map {
                val w = wordsA.getJSONObject(it)
                PlacedWord(w.getString("t"), w.getString("d"), Cell(w.getInt("r"), w.getInt("c")), Direction.valueOf(w.getString("dir")))
            },
            seed = p.getLong("seed"),
            dailyDate = p.optString("daily").ifEmpty { null },
            customId = p.optString("custom").ifEmpty { null },
        )
        val foundA = o.getJSONArray("found")
        val found = (0 until foundA.length()).map {
            val f = foundA.getJSONArray(it)
            FoundWord(f.getInt(0), Selection(Cell(f.getInt(1), f.getInt(2)), Cell(f.getInt(3), f.getInt(4))), f.getInt(5))
        }
        val hintedA = o.optJSONArray("hinted") ?: JSONArray()
        return GameState(
            puzzle = puzzle,
            found = found,
            elapsed = o.optInt("elapsed"),
            hinted = (0 until hintedA.length()).map { hintedA.getInt(it) }.toSet(),
            hintsUsed = o.optInt("hintsUsed"),
            paused = false,
        )
    }

    private fun difficultyOf(name: String?): Difficulty? = Difficulty.entries.firstOrNull { it.name == name }

    companion object {
        const val STARTING_HINTS = 5
    }
}
