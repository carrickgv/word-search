package app.wordsafari.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import app.wordsafari.game.Cell
import app.wordsafari.game.GameState
import app.wordsafari.game.Selection
import app.wordsafari.ui.theme.HighlightColors
import app.wordsafari.ui.theme.LocalExtraColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

private val DIR_DC = intArrayOf(1, 1, 0, -1, -1, -1, 0, 1)
private val DIR_DR = intArrayOf(0, 1, 1, 1, 0, -1, -1, -1)

/**
 * The letter grid. Players either drag across a word, or tap its first and then its last letter.
 * Drags snap to the nearest of the eight directions so a slightly wobbly swipe still works.
 */
@Composable
fun WordGrid(
    state: GameState,
    hapticsOn: Boolean,
    letterFill: Float = 0.5f,
    highContrast: Boolean = false,
    onSubmit: (Selection) -> Int?,
    onPreview: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val puzzle = state.puzzle
    val n = puzzle.size
    val scheme = MaterialTheme.colorScheme
    val dark = LocalExtraColors.current.isDark
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    val currentSubmit by rememberUpdatedState(onSubmit)
    val currentPreview by rememberUpdatedState(onPreview)
    val currentHaptics by rememberUpdatedState(hapticsOn)

    var drag by remember(puzzle) { mutableStateOf<Selection?>(null) }
    var anchor by remember(puzzle) { mutableStateOf<Cell?>(null) }
    var miss by remember { mutableStateOf<Selection?>(null) }
    val missAlpha = remember { Animatable(0f) }
    LaunchedEffect(miss) {
        if (miss != null) {
            missAlpha.snapTo(1f)
            missAlpha.animateTo(0f, tween(500))
            miss = null
        }
    }

    // Grow the highlighter across a freshly found word.
    val initialFound = remember(puzzle) { state.found.size }
    val foundAnim = remember { Animatable(1f) }
    LaunchedEffect(state.found.size) {
        if (state.found.size != initialFound) {
            foundAnim.snapTo(0f)
            foundAnim.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
        }
    }

    val pulse by rememberInfiniteTransition(label = "hint").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )

    val foundCells = remember(state.found) {
        state.found.flatMapTo(HashSet()) { it.selection.cells() }
    }

    BoxWithConstraints(
        modifier
            .aspectRatio(1f)
            .semantics { contentDescription = "Word search grid, ${state.remaining} words remaining" }
    ) {
        val density = LocalDensity.current
        val cellPx = with(density) { maxWidth.toPx() } / n
        // Size from pixels directly so the user's font scale doesn't push letters out of their squares.
        val letterStyle = TextStyle(
            fontSize = (cellPx * letterFill / density.density / density.fontScale).sp,
            fontWeight = if (highContrast) FontWeight.Black else FontWeight.Bold,
        )
        val layouts = remember(cellPx, letterFill, highContrast, density) {
            ('A'..'Z').associateWith { textMeasurer.measure(it.toString(), letterStyle) }
        }

        fun cellAt(o: Offset): Cell? {
            val c = (o.x / cellPx).toInt()
            val r = (o.y / cellPx).toInt()
            return if (o.x >= 0 && o.y >= 0 && r in 0 until n && c in 0 until n) Cell(r, c) else null
        }

        fun snap(start: Cell, o: Offset): Cell {
            val vx = (o.x - (start.c + 0.5f) * cellPx) / cellPx
            val vy = (o.y - (start.r + 0.5f) * cellPx) / cellPx
            if (hypot(vx, vy) < 0.5f) return start
            val idx = (((atan2(vy, vx) / (PI / 4)).roundToInt()) % 8 + 8) % 8
            val dc = DIR_DC[idx]
            val dr = DIR_DR[idx]
            var steps = ((vx * dc + vy * dr) / (dc * dc + dr * dr)).roundToInt().coerceAtLeast(0)
            while (steps > 0 && (start.r + dr * steps !in 0 until n || start.c + dc * steps !in 0 until n)) steps--
            return Cell(start.r + dr * steps, start.c + dc * steps)
        }

        fun lettersOf(sel: Selection) = sel.cells().joinToString("") { puzzle.letterAt(it).toString() }

        fun handle(sel: Selection) {
            val result = currentSubmit(sel)
            if (result == null) {
                if (sel.cells().size >= 2) miss = sel
            } else if (currentHaptics) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }

        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(puzzle, cellPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = cellAt(down.position) ?: return@awaitEachGesture
                        var end = start
                        var moved = false
                        drag = Selection(start, start)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            val snapped = snap(start, change.position)
                            if (snapped != end) {
                                end = snapped
                                moved = true
                                val sel = Selection(start, end)
                                drag = sel
                                currentPreview(lettersOf(sel))
                                if (currentHaptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            if (change.positionChange() != Offset.Zero) change.consume()
                        }
                        drag = null
                        currentPreview(null)
                        if (moved) {
                            if (end != start) handle(Selection(start, end))
                            anchor = null
                        } else {
                            // Tap mode: first tap sets an anchor, second tap completes the line.
                            val a = anchor
                            anchor = when {
                                a == null -> start
                                a == start -> null
                                Selection(a, start).isLine -> {
                                    handle(Selection(a, start)); null
                                }
                                else -> start
                            }
                        }
                    }
                }
        ) {
            fun center(c: Cell) = Offset((c.c + 0.5f) * cellPx, (c.r + 0.5f) * cellPx)
            val stroke = cellPx * 0.8f

            state.found.forEachIndexed { i, f ->
                val color = HighlightColors[f.colorIndex % HighlightColors.size].copy(alpha = if (dark) 0.5f else 0.55f)
                val s = center(f.selection.start)
                var e = center(f.selection.end)
                if (i == state.found.lastIndex) e = lerp(s, e, foundAnim.value)
                drawLine(color, s, e, strokeWidth = stroke, cap = StrokeCap.Round)
            }

            state.hinted.forEach { i ->
                val c = center(puzzle.words[i].start)
                val radius = cellPx * (0.4f + 0.08f * pulse)
                drawCircle(scheme.tertiary.copy(alpha = 0.25f + 0.25f * pulse), radius, c)
                drawCircle(scheme.tertiary, radius, c, style = Stroke(width = cellPx * 0.07f))
            }

            anchor?.let {
                drawCircle(scheme.primary.copy(alpha = 0.35f), stroke / 2, center(it))
                drawCircle(scheme.primary, stroke / 2, center(it), style = Stroke(width = cellPx * 0.06f))
            }

            drag?.let { sel ->
                if (sel.isLine) {
                    drawLine(scheme.primary.copy(alpha = 0.38f), center(sel.start), center(sel.end), stroke, StrokeCap.Round)
                }
            }

            miss?.let { sel ->
                drawLine(scheme.error.copy(alpha = 0.45f * missAlpha.value), center(sel.start), center(sel.end), stroke, StrokeCap.Round)
            }

            val dragCells = drag?.cells()?.toHashSet() ?: emptySet()
            for (r in 0 until n) for (c in 0 until n) {
                val layout = layouts[puzzle.grid[r][c]] ?: continue
                val cell = Cell(r, c)
                val ctr = center(cell)
                val color = when {
                    cell in dragCells -> scheme.primary
                    highContrast -> if (dark) Color.White else Color.Black
                    cell in foundCells -> scheme.onSurface
                    else -> scheme.onSurface.copy(alpha = 0.85f)
                }
                drawText(
                    layout,
                    color = color,
                    topLeft = Offset(ctr.x - layout.size.width / 2f, ctr.y - layout.size.height / 2f),
                )
            }
        }
    }
}
