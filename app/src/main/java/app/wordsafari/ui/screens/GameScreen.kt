package app.wordsafari.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.wordsafari.game.GameState
import app.wordsafari.ui.AppViewModel
import app.wordsafari.ui.Completion
import app.wordsafari.ui.components.Confetti
import app.wordsafari.ui.components.Pill
import app.wordsafari.ui.components.Stars
import app.wordsafari.ui.components.formatTime
import app.wordsafari.ui.theme.HighlightColors
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun GameScreen(vm: AppViewModel) {
    val g = vm.game ?: return
    val settings = vm.settings

    // Pause whenever the app goes to the background.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_PAUSE) vm.setPaused(true) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val view = LocalView.current
    DisposableEffect(settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(g.paused, g.completed, g.puzzle) {
        if (!g.paused && !g.completed) {
            while (true) {
                delay(1000)
                vm.tick()
            }
        }
    }

    var preview by remember { mutableStateOf<String?>(null) }
    var lastFound by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(lastFound) {
        if (lastFound != null) {
            delay(1400)
            lastFound = null
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            GameTopBar(g, settings.showTimer, onBack = { vm.back() }, onPause = { vm.setPaused(!g.paused) })

            val progress by animateFloatAsState(
                if (g.puzzle.words.isEmpty()) 0f else g.found.size / g.puzzle.words.size.toFloat(),
                label = "progress",
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                drawStopIndicator = {},
            )

            BoxWithConstraints(Modifier.fillMaxSize()) {
                val landscape = maxWidth > maxHeight * 1.1f
                val gridBlock: @Composable (Modifier) -> Unit = { mod ->
                    GridCard(
                        g = g,
                        hapticsOn = settings.haptics,
                        letterFill = settings.letterFill,
                        highContrast = settings.highContrast,
                        compact = settings.textSize > 0,
                        onSubmit = { sel ->
                            vm.submit(sel)?.also { lastFound = g.puzzle.words[it].display }
                        },
                        onPreview = { preview = it },
                        onResume = { vm.setPaused(false) },
                        modifier = mod,
                    )
                }
                if (landscape) {
                    Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        gridBlock(Modifier.fillMaxHeight().aspectRatio(1f, matchHeightConstraintsFirst = true))
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            StatusLine(g, preview, lastFound)
                            WordList(g, Modifier.weight(1f))
                            HintBar(vm, g)
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                        StatusLine(g, preview, lastFound)
                        gridBlock(
                            Modifier
                                .padding(horizontal = if (settings.textSize > 0) 4.dp else 12.dp)
                                .widthIn(max = 560.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                        WordList(g, Modifier.weight(1f).padding(top = 8.dp))
                        HintBar(vm, g)
                    }
                }
            }
        }

        vm.completion?.let { c ->
            CompletionOverlay(
                c = c,
                g = g,
                onNext = { vm.nextPuzzle() },
                onHome = { vm.goHome() },
            )
        }
    }
}

@Composable
private fun GameTopBar(g: GameState, showTimer: Boolean, onBack: () -> Unit, onPause: () -> Unit) {
    val p = g.puzzle
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
        Column(Modifier.weight(1f)) {
            Text(
                "${p.emoji}  ${p.title}",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val sub = when {
                p.dailyDate != null -> "Daily · " + LocalDate.parse(p.dailyDate).format(DateTimeFormatter.ofPattern("EEE, MMM d")) + " · ${p.difficulty.label}"
                p.customId != null -> "Custom · ${p.size}×${p.size}"
                else -> p.difficulty.label + " · ${p.size}×${p.size}"
            }
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (showTimer) {
            Pill(
                formatTime(g.elapsed),
                icon = Icons.Rounded.Timer,
                container = MaterialTheme.colorScheme.secondaryContainer,
                content = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        IconButton(onClick = onPause, enabled = !g.completed) {
            Icon(if (g.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = if (g.paused) "Resume" else "Pause")
        }
    }
}

@Composable
private fun StatusLine(g: GameState, preview: String?, lastFound: String?) {
    Box(Modifier.fillMaxWidth().heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
        val state = when {
            preview != null && preview.length > 1 -> "p:$preview"
            lastFound != null -> "f:$lastFound"
            else -> "c:${g.found.size}/${g.puzzle.words.size}"
        }
        AnimatedContent(
            targetState = state,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith fadeOut() },
            label = "status",
        ) { s ->
            val body = s.substring(2)
            when (s[0]) {
                'p' -> Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                    Text(
                        body,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp,
                        fontSize = 18.sp,
                    )
                }
                'f' -> Text(
                    "✓  $body",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
                else -> Text(
                    "$body words found",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GridCard(
    g: GameState,
    hapticsOn: Boolean,
    letterFill: Float,
    highContrast: Boolean,
    compact: Boolean,
    onSubmit: (app.wordsafari.game.Selection) -> Int?,
    onPreview: (String?) -> Unit,
    onResume: () -> Unit,
    modifier: Modifier,
) {
    Surface(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(24.dp), clip = false),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Box(Modifier.padding(if (compact) 3.dp else 8.dp), contentAlignment = Alignment.Center) {
            if (g.paused) {
                Box(Modifier.aspectRatio(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏸", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Paused", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${g.found.size} of ${g.puzzle.words.size} found · ${formatTime(g.elapsed)}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(onClick = onResume, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Resume")
                        }
                    }
                }
            } else {
                WordGrid(
                    state = g,
                    hapticsOn = hapticsOn,
                    letterFill = letterFill,
                    highContrast = highContrast,
                    onSubmit = onSubmit,
                    onPreview = onPreview,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordList(g: GameState, modifier: Modifier) {
    val foundBy = remember(g.found) { g.found.associateBy { it.index } }
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            g.puzzle.words.forEachIndexed { i, w ->
                val f = foundBy[i]
                WordChip(
                    text = w.display,
                    foundColor = f?.let { HighlightColors[it.colorIndex % HighlightColors.size] },
                    hinted = i in g.hinted,
                    justFound = i == g.lastFoundIndex,
                )
            }
        }
    }
}

@Composable
private fun WordChip(text: String, foundColor: Color?, hinted: Boolean, justFound: Boolean) {
    val found = foundColor != null
    val pop = remember { Animatable(1f) }
    LaunchedEffect(justFound, found) {
        if (justFound && found) {
            pop.snapTo(1.25f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }
    val scale = pop.value
    Surface(
        modifier = Modifier.scale(scale),
        shape = RoundedCornerShape(50),
        color = foundColor?.copy(alpha = 0.28f) ?: MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            if (hinted) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = "Hinted", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                textDecoration = if (found) TextDecoration.LineThrough else null,
                color = if (found) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun HintBar(vm: AppViewModel, g: GameState) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        BadgedBox(badge = {
            Badge(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary) {
                Text("${vm.hints}")
            }
        }) {
            FilledTonalButton(
                onClick = { vm.useHint() },
                enabled = vm.hints > 0 && !g.paused && !g.completed && g.hinted.size < g.remaining,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (vm.hints > 0) "Hint" else "No hints left")
            }
        }
    }
}

@Composable
private fun CompletionOverlay(c: Completion, g: GameState, onNext: () -> Unit, onHome: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.padding(28.dp).widthIn(max = 420.dp),
            shadowElevation = 12.dp,
        ) {
            Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (c.isDaily) "🏆" else "🎉", fontSize = 52.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (c.isDaily) "Daily Solved!" else listOf("Brilliant!", "Well Done!", "Nailed It!", "Superb!")[(g.puzzle.seed and 3).toInt()],
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Stars(c.stars)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ResultStat(formatTime(c.time), "Time", Modifier.weight(1f))
                    ResultStat("${c.wordCount}", "Words", Modifier.weight(1f))
                    ResultStat("+${c.hintsEarned}", "Hints", Modifier.weight(1f))
                }
                if (c.newBest) {
                    Spacer(Modifier.height(12.dp))
                    Pill(
                        "New best time for ${g.puzzle.difficulty.label}!",
                        container = MaterialTheme.colorScheme.tertiaryContainer,
                        content = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                Spacer(Modifier.height(22.dp))
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(if (c.isDaily) "Done" else "Next Puzzle")
                }
                Spacer(Modifier.height(8.dp))
                if (c.isDaily) {
                    TextButton(onClick = onHome) { Text("Home") }
                } else {
                    OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Home") }
                }
            }
        }
        Confetti()
    }
}

@Composable
private fun ResultStat(value: String, label: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = modifier) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
