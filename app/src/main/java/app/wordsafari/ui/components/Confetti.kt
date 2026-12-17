package app.wordsafari.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import app.wordsafari.ui.theme.HighlightColors
import kotlin.math.sin
import kotlin.random.Random

private data class Piece(
    val x: Float, val delay: Float, val speed: Float, val drift: Float,
    val spin: Float, val w: Float, val h: Float, val color: Int,
)

/** A burst of falling confetti, played once over [durationMs]. */
@Composable
fun Confetti(modifier: Modifier = Modifier, durationMs: Long = 3800) {
    val pieces = remember {
        List(140) {
            Piece(
                x = Random.nextFloat(),
                delay = Random.nextFloat() * 0.35f,
                speed = 0.55f + Random.nextFloat() * 0.6f,
                drift = (Random.nextFloat() - 0.5f) * 0.25f,
                spin = (Random.nextFloat() - 0.5f) * 900f,
                w = 8f + Random.nextFloat() * 10f,
                h = 5f + Random.nextFloat() * 6f,
                color = Random.nextInt(HighlightColors.size),
            )
        }
    }
    var elapsed by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (elapsed < durationMs) {
            elapsed = withFrameMillis { it } - start
        }
    }
    if (elapsed >= durationMs) return
    Canvas(modifier.fillMaxSize()) {
        val t = elapsed / 1000f
        val density = this.density
        pieces.forEach { p ->
            val life = t - p.delay * 1.5f
            if (life < 0) return@forEach
            val y = -40f + life * p.speed * size.height * 0.55f
            if (y > size.height + 40) return@forEach
            val x = p.x * size.width + sin(life * 3f + p.x * 10f) * 30f * density + p.drift * life * size.width
            val alpha = (1f - (t * 1000f / durationMs)).coerceIn(0f, 1f).let { if (it > 0.25f) 1f else it * 4f }
            rotate(p.spin * life, pivot = Offset(x, y)) {
                drawRect(
                    color = HighlightColors[p.color].copy(alpha = alpha),
                    topLeft = Offset(x - p.w * density / 2, y - p.h * density / 2),
                    size = Size(p.w * density, p.h * density),
                )
            }
        }
    }
}
