package app.wordsafari.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.wordsafari.data.WordBank
import app.wordsafari.ui.AppViewModel
import app.wordsafari.ui.components.ScreenTopBar
import app.wordsafari.ui.components.StatTile
import app.wordsafari.ui.components.formatTime
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun DailyScreen(vm: AppViewModel) {
    val today = vm.today()
    var monthOffset by rememberSaveable { mutableStateOf(0) }
    val month = YearMonth.from(today).minusMonths(monthOffset.toLong())
    var selected by rememberSaveable { mutableStateOf(today.toString()) }
    val selectedDate = LocalDate.parse(selected)

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenTopBar("Daily Challenges", onBack = { vm.back() })
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("${vm.daily.currentStreak(today)}", "Current streak", Icons.Rounded.LocalFireDepartment, Color(0xFFFF6B00), Modifier.weight(1f))
                StatTile("${vm.daily.bestStreak()}", "Best streak", Icons.Rounded.EmojiEvents, Color(0xFFF59F00), Modifier.weight(1f))
                StatTile("${vm.daily.times.size}", "Solved", Icons.Rounded.EventAvailable, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }

            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { monthOffset++ }, enabled = monthOffset < 24) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Previous month")
                        }
                        Text(
                            month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        IconButton(onClick = { monthOffset-- }, enabled = monthOffset > 0) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Next month")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                            Text(
                                it,
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val leading = month.atDay(1).dayOfWeek.value - 1
                    val days = month.lengthOfMonth()
                    val rows = (leading + days + 6) / 7
                    for (row in 0 until rows) {
                        Row {
                            for (col in 0 until 7) {
                                val dayNum = row * 7 + col - leading + 1
                                Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                                    if (dayNum in 1..days) {
                                        val date = month.atDay(dayNum)
                                        DayCell(
                                            day = dayNum,
                                            solved = date.toString() in vm.daily.times,
                                            onTime = date.toString() in vm.daily.onTime,
                                            isToday = date == today,
                                            isSelected = date.toString() == selected,
                                            enabled = !date.isAfter(today),
                                            onClick = { selected = date.toString() },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ---------- selected day ----------
            val cat = WordBank.dailyCategory(selectedDate)
            val diff = WordBank.dailyDifficulty(selectedDate)
            val time = vm.daily.times[selected]
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
                Column(Modifier.padding(20.dp).fillMaxWidth()) {
                    Text(
                        selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        "${cat.emoji} ${cat.name} · ${diff.label}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        when {
                            time != null -> "Solved in ${formatTime(time)}"
                            selectedDate == today -> "Solve today to keep your streak going!"
                            else -> "Missed it? Play from the archive (doesn't count toward streaks)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (time != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = { vm.startDaily(selectedDate) }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                        Text(if (time != null) "Play Again" else "Play")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DayCell(day: Int, solved: Boolean, onTime: Boolean, isToday: Boolean, isSelected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val bg = when {
        onTime -> scheme.primary
        solved -> scheme.primaryContainer
        else -> Color.Transparent
    }
    val fg = when {
        onTime -> scheme.onPrimary
        solved -> scheme.onPrimaryContainer
        !enabled -> scheme.onSurface.copy(alpha = 0.3f)
        else -> scheme.onSurface
    }
    var m = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .background(bg)
    if (isSelected) m = m.border(2.dp, scheme.tertiary, CircleShape)
    else if (isToday) m = m.border(2.dp, scheme.primary, CircleShape)
    Box(m.clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Text("$day", color = fg, fontWeight = if (isToday || solved) FontWeight.Bold else FontWeight.Normal)
    }
}
