package app.wordsafari.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.wordsafari.data.WordBank
import app.wordsafari.game.Difficulty
import app.wordsafari.ui.AppViewModel
import app.wordsafari.ui.components.ScreenTopBar
import app.wordsafari.ui.components.StatTile
import app.wordsafari.ui.components.formatDuration
import app.wordsafari.ui.components.formatTime

@Composable
fun StatsScreen(vm: AppViewModel) {
    val s = vm.stats
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenTopBar("Statistics", onBack = { vm.back() })
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("${s.puzzlesSolved}", "Puzzles solved", Icons.Rounded.Extension, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                StatTile("${s.wordsFound}", "Words found", Icons.Rounded.Spellcheck, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(formatDuration(s.timePlayed), "Time played", Icons.Rounded.Schedule, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                StatTile("${s.perfectGames}", "3-star solves", Icons.Rounded.AutoAwesome, Color(0xFFF59F00), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("${vm.daily.bestStreak()}", "Best daily streak", Icons.Rounded.LocalFireDepartment, Color(0xFFFF6B00), Modifier.weight(1f))
                StatTile("${s.hintsUsed}", "Hints used", Icons.Rounded.Lightbulb, Color(0xFFE64980), Modifier.weight(1f))
            }

            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
                Column(Modifier.padding(20.dp)) {
                    Text("By difficulty", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Row {
                        Header("", 1.3f); Header("Solved", 1f); Header("Best", 1f); Header("Average", 1f)
                    }
                    Difficulty.entries.forEach { d ->
                        val ds = s.forDifficulty(d)
                        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(d.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1.3f))
                            Cell("${ds.solved}")
                            Cell(if (ds.solved > 0) formatTime(ds.bestTime) else "–")
                            Cell(if (ds.solved > 0) formatTime(ds.averageTime) else "–")
                        }
                    }
                }
            }

            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
                Column(Modifier.padding(20.dp)) {
                    Text("Favourite themes", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    val top = s.categorySolved.entries.sortedByDescending { it.value }.take(5)
                    if (top.isEmpty()) {
                        Text("Solve a few puzzles to see your favourites here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val max = top.maxOfOrNull { it.value } ?: 1
                    top.forEach { (id, count) ->
                        val cat = WordBank.byId(id)
                        val name = cat?.let { "${it.emoji} ${it.name}" } ?: if (id == "custom") "✏️ Custom" else id
                        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(name, modifier = Modifier.width(140.dp), maxLines = 1)
                            Box(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(count / max.toFloat())
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                            Text("$count", modifier = Modifier.width(36.dp), textAlign = TextAlign.End, fontSize = 14.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Header(text: String, weight: Float) {
    Text(
        text,
        modifier = Modifier.weight(weight),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = if (text.isEmpty()) TextAlign.Start else TextAlign.End,
    )
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Cell(text: String) {
    Text(text, modifier = Modifier.weight(1f), textAlign = TextAlign.End, style = MaterialTheme.typography.bodyMedium)
}
