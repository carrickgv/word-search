package app.wordsafari.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import app.wordsafari.data.Category
import app.wordsafari.data.CustomPuzzle
import app.wordsafari.data.DailyRecord
import app.wordsafari.data.DifficultyStats
import app.wordsafari.data.Settings
import app.wordsafari.data.Stats
import app.wordsafari.data.Storage
import app.wordsafari.data.WordBank
import app.wordsafari.game.Difficulty
import app.wordsafari.game.FoundWord
import app.wordsafari.game.GameState
import app.wordsafari.game.Matcher
import app.wordsafari.game.Puzzle
import app.wordsafari.game.PuzzleGenerator
import app.wordsafari.game.Selection
import java.time.LocalDate
import java.util.UUID
import kotlin.random.Random

enum class Screen { Home, Categories, Game, Daily, Stats, Settings, Custom }

data class Completion(
    val time: Int,
    val stars: Int,
    val newBest: Boolean,
    val hintsEarned: Int,
    val isDaily: Boolean,
    val wordCount: Int,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Storage(app)

    var settings by mutableStateOf(store.loadSettings())
        private set
    var stats by mutableStateOf(store.loadStats())
        private set
    var daily by mutableStateOf(store.loadDaily())
        private set
    var customs by mutableStateOf(store.loadCustoms())
        private set
    var hints by mutableIntStateOf(store.hints)
        private set
    var game by mutableStateOf<GameState?>(null)
        private set
    var savedGame by mutableStateOf(store.loadGame())
        private set
    var completion by mutableStateOf<Completion?>(null)
        private set
    var showOnboarding by mutableStateOf(!store.onboarded)
        private set

    val backStack = mutableStateListOf(Screen.Home)
    val screen: Screen get() = backStack.last()

    fun today(): LocalDate = LocalDate.now()

    // ---------------- navigation ----------------
    fun navigate(s: Screen) {
        if (backStack.last() != s) backStack.add(s)
    }

    /** Returns false when there is nothing left to pop (the activity should close). */
    fun back(): Boolean {
        if (backStack.size <= 1) return false
        if (screen == Screen.Game) leaveGame() else backStack.removeAt(backStack.lastIndex)
        return true
    }

    fun dismissOnboarding() {
        showOnboarding = false
        store.onboarded = true
    }

    // ---------------- settings ----------------
    fun updateSettings(block: Settings.() -> Settings) {
        settings = settings.block()
        store.saveSettings(settings)
    }

    fun resetProgress() {
        store.resetProgress()
        stats = Stats()
        daily = DailyRecord()
        hints = store.hints
        savedGame = null
    }

    // ---------------- starting games ----------------
    private fun startPuzzle(p: Puzzle) {
        completion = null
        val g = GameState(p)
        game = g
        savedGame = g
        store.saveGame(g)
        if (screen == Screen.Game) return
        navigate(Screen.Game)
    }

    fun setDifficulty(d: Difficulty) = updateSettings { copy(lastDifficulty = d) }

    fun startCategory(category: Category, difficulty: Difficulty = settings.lastDifficulty) {
        setDifficulty(difficulty)
        startPuzzle(
            PuzzleGenerator.generate(
                title = category.name,
                categoryId = category.id,
                emoji = category.emoji,
                entries = category.words,
                difficulty = difficulty,
                seed = Random.nextLong(),
            )
        )
    }

    fun quickPlay() = startCategory(WordBank.categories.random())

    fun startDaily(date: LocalDate = today()) = startPuzzle(WordBank.daily(date))

    fun startCustom(custom: CustomPuzzle) {
        val longest = custom.words.maxOfOrNull { PuzzleGenerator.normalize(it).length } ?: 0
        val size = maxOf(custom.difficulty.size, longest).coerceAtMost(PuzzleGenerator.MAX_SIZE)
        val count = custom.words.size.coerceAtMost(maxOf(custom.difficulty.wordCount, size + 4))
        startPuzzle(
            PuzzleGenerator.generate(
                title = custom.title,
                categoryId = "custom",
                emoji = "✏️",
                entries = custom.words,
                difficulty = custom.difficulty,
                seed = Random.nextLong(),
                customId = custom.id,
                sizeOverride = size,
                wordCountOverride = count,
            )
        )
        customs = customs.map { if (it.id == custom.id) it.copy(plays = it.plays + 1) else it }
        store.saveCustoms(customs)
    }

    fun continueGame() {
        val g = savedGame ?: return
        completion = null
        game = g.copy(paused = false)
        navigate(Screen.Game)
    }

    fun nextPuzzle() {
        val p = game?.puzzle ?: return
        when {
            p.dailyDate != null -> {
                completion = null
                leaveGame()
            }
            p.customId != null -> customs.firstOrNull { it.id == p.customId }?.let { startCustom(it) } ?: leaveGame()
            else -> WordBank.byId(p.categoryId)?.let { startCategory(it, p.difficulty) } ?: quickPlay()
        }
    }

    fun leaveGame() {
        game?.takeIf { !it.completed }?.let {
            val g = it.copy(paused = false)
            store.saveGame(g)
            savedGame = g
        }
        game = null
        completion = null
        if (screen == Screen.Game) backStack.removeAt(backStack.lastIndex)
    }

    fun goHome() {
        leaveGame()
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    // ---------------- custom puzzles ----------------
    fun addCustom(title: String, words: List<String>, difficulty: Difficulty): CustomPuzzle {
        val c = CustomPuzzle(UUID.randomUUID().toString(), title.ifBlank { "My Puzzle" }, words, difficulty)
        customs = listOf(c) + customs
        store.saveCustoms(customs)
        return c
    }

    fun deleteCustom(id: String) {
        customs = customs.filterNot { it.id == id }
        store.saveCustoms(customs)
    }

    // ---------------- gameplay ----------------
    /** Returns the index of the word found, or null on a miss. */
    fun submit(selection: Selection): Int? {
        val g = game ?: return null
        if (g.completed || g.paused) return null
        val idx = Matcher.match(g, selection) ?: return null
        val found = g.found + FoundWord(idx, selection, g.found.size)
        var next = g.copy(found = found, lastFoundIndex = idx, hinted = g.hinted - idx)
        if (found.size == g.puzzle.words.size) {
            next = next.copy(completed = true)
            game = next
            onCompleted(next)
        } else {
            game = next
            savedGame = next
            store.saveGame(next)
        }
        return idx
    }

    fun useHint(): Boolean {
        val g = game ?: return false
        if (hints <= 0 || g.completed) return false
        val candidates = g.puzzle.words.indices.filter { it !in g.foundIndices && it !in g.hinted }
        if (candidates.isEmpty()) return false
        hints -= 1
        store.hints = hints
        val next = g.copy(hinted = g.hinted + candidates.random(), hintsUsed = g.hintsUsed + 1)
        game = next
        store.saveGame(next)
        return true
    }

    fun tick() {
        val g = game ?: return
        if (g.paused || g.completed) return
        game = g.copy(elapsed = g.elapsed + 1)
        if (g.elapsed % 10 == 0) store.saveGame(game)
    }

    fun setPaused(paused: Boolean) {
        val g = game ?: return
        if (g.completed) return
        game = g.copy(paused = paused)
        store.saveGame(game)
        savedGame = game
    }

    private fun onCompleted(g: GameState) {
        val p = g.puzzle
        val prev = stats.forDifficulty(p.difficulty)
        val newBest = prev.bestTime == 0 || g.elapsed < prev.bestTime
        val stars = when {
            g.hintsUsed == 0 && g.elapsed <= p.difficulty.parSeconds -> 3
            g.hintsUsed <= 1 && g.elapsed <= p.difficulty.parSeconds * 2 -> 2
            else -> 1
        }

        val isDaily = p.dailyDate != null
        val isToday = p.dailyDate == today().toString()
        var earned = 1
        if (stars == 3) earned += 1
        if (isToday && p.dailyDate !in daily.onTime) earned += 2

        stats = stats.copy(
            perDifficulty = stats.perDifficulty + (p.difficulty to DifficultyStats(
                solved = prev.solved + 1,
                bestTime = if (newBest) g.elapsed else prev.bestTime,
                totalTime = prev.totalTime + g.elapsed,
            )),
            wordsFound = stats.wordsFound + p.words.size,
            hintsUsed = stats.hintsUsed + g.hintsUsed,
            perfectGames = stats.perfectGames + if (stars == 3) 1 else 0,
            categorySolved = stats.categorySolved + (p.categoryId to (stats.categorySolved[p.categoryId] ?: 0) + 1),
        )
        store.saveStats(stats)

        if (isDaily) {
            val date = p.dailyDate!!
            val bestTime = daily.times[date]?.let { minOf(it, g.elapsed) } ?: g.elapsed
            daily = daily.copy(
                times = daily.times + (date to bestTime),
                onTime = if (isToday) daily.onTime + date else daily.onTime,
            )
            store.saveDaily(daily)
        }

        hints += earned
        store.hints = hints
        store.saveGame(null)
        savedGame = null
        completion = Completion(g.elapsed, stars, newBest && prev.solved > 0, earned, isDaily, p.words.size)
    }
}
