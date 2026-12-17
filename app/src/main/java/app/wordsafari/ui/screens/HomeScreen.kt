package app.wordsafari.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.wordsafari.data.WordBank
import app.wordsafari.ui.AppViewModel
import app.wordsafari.ui.Screen
import app.wordsafari.ui.components.DifficultySelector
import app.wordsafari.ui.components.Pill
import app.wordsafari.ui.components.formatTime
import app.wordsafari.ui.components.gradientBrush
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(vm: AppViewModel) {
    val today = vm.today()
    val streak = vm.daily.currentStreak(today)
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // ---------- header ----------
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(gradientBrush())
                .statusBarsPadding()
                .padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 72.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        val hour = LocalTime.now().hour
                        Text(
                            when (hour) { in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening" },
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text("Word Safari", color = Color.White, style = MaterialTheme.typography.headlineLarge)
                    }
                    IconButton(onClick = { vm.navigate(Screen.Settings) }) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("$streak day streak", Icons.Rounded.LocalFireDepartment, Color.White.copy(alpha = 0.2f), Color.White)
                    Pill("${vm.hints} hints", Icons.Rounded.Lightbulb, Color.White.copy(alpha = 0.2f), Color.White)
                }
            }
        }

        Column(
            Modifier
                .offset(y = (-52).dp)
                .padding(horizontal = 20.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DailyCard(vm)
            vm.savedGame?.let { ContinueCard(vm) }

            // ---------- quick play ----------
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
                Column(Modifier.padding(20.dp)) {
                    Text("Quick Play", style = MaterialTheme.typography.titleLarge)
                    Text(
                        vm.settings.lastDifficulty.blurb,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    DifficultySelector(vm.settings.lastDifficulty, onSelect = { vm.setDifficulty(it) })
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { vm.quickPlay() },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Play Random Theme", fontSize = 17.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MenuTile(
                    "Themes", "${WordBank.categories.size} word packs", Icons.Rounded.GridView,
                    MaterialTheme.colorScheme.primary, Modifier.weight(1f),
                ) { vm.navigate(Screen.Categories) }
                MenuTile(
                    "Create", "Your own words", Icons.Rounded.Edit,
                    MaterialTheme.colorScheme.secondary, Modifier.weight(1f),
                ) { vm.navigate(Screen.Custom) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MenuTile(
                    "Calendar", "Daily archive", Icons.Rounded.CalendarMonth,
                    MaterialTheme.colorScheme.tertiary, Modifier.weight(1f),
                ) { vm.navigate(Screen.Daily) }
                MenuTile(
                    "Stats", "${vm.stats.puzzlesSolved} solved", Icons.Rounded.BarChart,
                    Color(0xFFE64980), Modifier.weight(1f),
                ) { vm.navigate(Screen.Stats) }
            }
        }
    }
}

@Composable
private fun DailyCard(vm: AppViewModel) {
    val today = vm.today()
    val category = WordBank.dailyCategory(today)
    val difficulty = WordBank.dailyDifficulty(today)
    val solvedTime = vm.daily.times[today.toString()]
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "DAILY CHALLENGE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.5.sp,
                    )
                    Text(
                        today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { Text(category.emoji, fontSize = 28.sp) }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "${category.name} · ${difficulty.label}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            if (solvedTime != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Solved in ${formatTime(solvedTime)}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { vm.startDaily() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                    ) { Text("Replay") }
                }
            } else {
                Button(
                    onClick = { vm.startDaily() },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Play Today's Puzzle", fontSize = 16.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ContinueCard(vm: AppViewModel) {
    val g = vm.savedGame ?: return
    val p = g.puzzle
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable { vm.continueGame() },
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center,
            ) { Text(p.emoji, fontSize = 24.sp) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Continue · ${p.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${p.difficulty.label} · ${g.found.size}/${p.words.size} words · ${formatTime(g.elapsed)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { if (p.words.isEmpty()) 0f else g.found.size / p.words.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    drawStopIndicator = {},
                )
            }
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Continue", tint = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun MenuTile(title: String, subtitle: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = modifier.clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(18.dp)) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, contentDescription = null, tint = tint) }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
