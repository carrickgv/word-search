package app.wordsafari.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.wordsafari.ui.theme.LocalExtraColors
import app.wordsafari.ui.AppViewModel
import app.wordsafari.ui.components.FitText
import app.wordsafari.ui.components.ScreenTopBar
import app.wordsafari.ui.theme.DYNAMIC_PALETTE
import app.wordsafari.ui.theme.Palettes

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val s = vm.settings
    var confirmReset by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenTopBar("Settings", onBack = { vm.back() })
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Section("Easier reading") {
                Text("Text size", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                val sizes = listOf("Standard", "Large", "Extra large")
                val sizeLabel = remember(s.textSize) { mutableStateOf(androidx.compose.ui.unit.TextUnit.Unspecified) }
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    sizes.forEachIndexed { i, label ->
                        SegmentedButton(
                            selected = s.textSize == i,
                            onClick = { vm.updateSettings { copy(textSize = i) } },
                            shape = SegmentedButtonDefaults.itemShape(i, sizes.size),
                            icon = {},
                        ) {
                            FitText(
                                label, MaterialTheme.typography.labelLarge, MaterialTheme.colorScheme.onSurface,
                                sharedSize = sizeLabel.also { if (it.value == androidx.compose.ui.unit.TextUnit.Unspecified) it.value = MaterialTheme.typography.labelLarge.fontSize },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LetterPreview(fill = s.letterFill, highContrast = s.highContrast)
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    "Bold, high-contrast letters",
                    "Heavier, darker letters in the puzzle grid",
                    s.highContrast,
                ) { vm.updateSettings { copy(highContrast = it) } }
            }

            Section("Appearance") {
                Text("Theme", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                val modes = listOf("System", "Light", "Dark")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { i, label ->
                        SegmentedButton(
                            selected = s.themeMode == i,
                            onClick = { vm.updateSettings { copy(themeMode = i) } },
                            shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                            icon = {},
                        ) { FitText(label, MaterialTheme.typography.labelLarge, MaterialTheme.colorScheme.onSurface) }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("Colour palette", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                val swatchLabel = remember(s.textSize) { mutableStateOf(androidx.compose.ui.unit.TextUnit.Unspecified) }
                if (swatchLabel.value == androidx.compose.ui.unit.TextUnit.Unspecified) swatchLabel.value = MaterialTheme.typography.labelSmall.fontSize
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Palettes.forEach { p ->
                        Swatch(
                            brush = Brush.linearGradient(listOf(p.primary, p.secondary)),
                            selected = s.palette == p.id,
                            label = p.name,
                            modifier = Modifier.weight(1f),
                            sharedSize = swatchLabel,
                        ) { vm.updateSettings { copy(palette = p.id) } }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(Modifier.height(4.dp))
                    ToggleRow(
                        "Match wallpaper colours",
                        "Use Material You dynamic colour",
                        s.palette == DYNAMIC_PALETTE,
                    ) { on -> vm.updateSettings { copy(palette = if (on) DYNAMIC_PALETTE else "safari") } }
                }
            }

            Section("Gameplay") {
                ToggleRow("Show timer", "Display the clock while you play", s.showTimer) { vm.updateSettings { copy(showTimer = it) } }
                ToggleRow("Haptic feedback", "Vibrate as you drag and find words", s.haptics) { vm.updateSettings { copy(haptics = it) } }
                ToggleRow("Keep screen on", "Stop the screen dimming mid-puzzle", s.keepScreenOn) { vm.updateSettings { copy(keepScreenOn = it) } }
            }

            Section("How to play") {
                Text(
                    "• Drag your finger across a word to select it — diagonal swipes snap into place.\n" +
                        "• Or tap the first letter, then tap the last letter.\n" +
                        "• Stuck? A hint circles the first letter of a hidden word.\n" +
                        "• Earn hints by finishing puzzles: +1 per puzzle, +1 for 3 stars, +2 for today's daily.\n" +
                        "• Stars: ★★★ for no hints within the par time.\n" +
                        "• Hard to read? Use Easier reading at the top of this page.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Section("Data") {
                OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Reset statistics & streaks", color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(8.dp))
                val version = remember {
                    val ctx = vm.getApplication<android.app.Application>()
                    runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
                }
                Text(
                    "Word Safari $version · works fully offline, no ads, no tracking",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset progress?") },
            text = { Text("This clears your statistics, daily streaks, hints and saved game. Custom puzzles are kept.") },
            confirmButton = {
                TextButton(onClick = { vm.resetProgress(); confirmReset = false }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

/** A strip of puzzle squares showing how big the grid letters will be. */
@Composable
private fun LetterPreview(fill: Float, highContrast: Boolean) {
    val density = LocalDensity.current
    val cell = 44.dp
    val fontSize = with(density) { (cell.toPx() * fill / density.density / density.fontScale).sp }
    val color = if (highContrast) {
        if (LocalExtraColors.current.isDark) Color.White else Color.Black
    } else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.Center) {
            "SAFARI".forEachIndexed { i, ch ->
                Box(
                    Modifier
                        .size(cell)
                        .background(if (i in 1..4) Color(0xFFFFC527).copy(alpha = 0.5f) else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        ch.toString(),
                        fontSize = fontSize,
                        color = color,
                        fontWeight = if (highContrast) FontWeight.Black else FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
        Column(Modifier.padding(20.dp).fillMaxWidth()) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun Swatch(brush: Brush, selected: Boolean, label: String, modifier: Modifier, sharedSize: androidx.compose.runtime.MutableState<androidx.compose.ui.unit.TextUnit>, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        var m = Modifier.size(40.dp).clip(CircleShape).background(brush)
        if (selected) m = m.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
        Box(m, contentAlignment = Alignment.Center) {
            if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White)
        }
        Spacer(Modifier.height(4.dp))
        FitText(label, MaterialTheme.typography.labelSmall, MaterialTheme.colorScheme.onSurface, sharedSize = sharedSize)
    }
}
