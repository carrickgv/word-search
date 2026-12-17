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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.wordsafari.data.CustomPuzzle
import app.wordsafari.game.Difficulty
import app.wordsafari.game.PuzzleGenerator
import app.wordsafari.ui.AppViewModel
import app.wordsafari.ui.components.DifficultySelector
import app.wordsafari.ui.components.ScreenTopBar

private fun parseWords(raw: String): List<String> =
    raw.split(',', '\n', ';')
        .map { it.trim() }
        .filter { PuzzleGenerator.normalize(it).length >= 3 }
        .distinctBy { PuzzleGenerator.normalize(it) }

@Composable
fun CustomScreen(vm: AppViewModel) {
    var title by rememberSaveable { mutableStateOf("") }
    var raw by rememberSaveable { mutableStateOf("") }
    var difficultyName by rememberSaveable { mutableStateOf(Difficulty.MEDIUM.name) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDelete by rememberSaveable { mutableStateOf<String?>(null) }
    val difficulty = Difficulty.valueOf(difficultyName)
    val words = parseWords(raw)
    val tooLong = words.filter { PuzzleGenerator.normalize(it).length > PuzzleGenerator.MAX_SIZE }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenTopBar("Create a Puzzle", onBack = { vm.back() })
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
                Column(Modifier.padding(20.dp)) {
                    Text("Make your own", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Spelling lists, birthday names, team members, inside jokes — turn any list into a puzzle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(40) },
                        label = { Text("Title") },
                        placeholder = { Text("Week 3 Spelling") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = raw,
                        onValueChange = { raw = it; error = null },
                        label = { Text("Words") },
                        placeholder = { Text("apple, banana, cherry…") },
                        supportingText = {
                            Text(
                                when {
                                    tooLong.isNotEmpty() -> "Too long (max ${PuzzleGenerator.MAX_SIZE} letters): ${tooLong.joinToString()}"
                                    else -> "${words.size} words · separate with commas or new lines"
                                }
                            )
                        },
                        isError = tooLong.isNotEmpty() || error != null,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    DifficultySelector(difficulty, onSelect = { difficultyName = it.name })
                    error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val valid = words.filter { PuzzleGenerator.normalize(it).length <= PuzzleGenerator.MAX_SIZE }
                            if (valid.size < 3) {
                                error = "Add at least 3 words of 3 or more letters."
                            } else {
                                val c = vm.addCustom(title.trim(), valid, difficulty)
                                title = ""; raw = ""
                                vm.startCustom(c)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Create & Play")
                    }
                }
            }

            if (vm.customs.isNotEmpty()) {
                Text("Your puzzles", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp, top = 8.dp))
                vm.customs.forEach { c -> CustomRow(c, onPlay = { vm.startCustom(c) }, onDelete = { pendingDelete = c.id }) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    pendingDelete?.let { id ->
        val c = vm.customs.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete puzzle?") },
            text = { Text("\"${c?.title ?: ""}\" will be removed.") },
            confirmButton = { TextButton(onClick = { vm.deleteCustom(id); pendingDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun CustomRow(c: CustomPuzzle, onPlay: () -> Unit, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onPlay),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) { Text("✏️", fontSize = 20.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(c.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${c.words.size} words · ${c.difficulty.label} · played ${c.plays}×",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onPlay) { Icon(Icons.Rounded.PlayArrow, contentDescription = "Play") }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete") }
        }
    }
}
