package app.wordsafari.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import app.wordsafari.ui.screens.CategoriesScreen
import app.wordsafari.ui.screens.CustomScreen
import app.wordsafari.ui.screens.DailyScreen
import app.wordsafari.ui.screens.GameScreen
import app.wordsafari.ui.screens.HomeScreen
import app.wordsafari.ui.screens.SettingsScreen
import app.wordsafari.ui.screens.StatsScreen
import app.wordsafari.ui.theme.LocalExtraColors

@Composable
fun WordSafariApp(vm: AppViewModel, onExit: () -> Unit) {
    val screen = vm.screen
    val dark = LocalExtraColors.current.isDark

    // Light status-bar icons over the gradient header on Home, otherwise follow the theme.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark && screen != Screen.Home
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    BackHandler {
        if (!vm.back()) onExit()
    }

    // Track depth so forward navigation slides in from the right and back slides out.
    val lastDepth = remember { intArrayOf(vm.backStack.size) }
    val forward = vm.backStack.size >= lastDepth[0]
    lastDepth[0] = vm.backStack.size

    // A Surface (not a plain Box) so text everywhere gets the theme's onBackground colour.
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(260)) { it / 5 * dir } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(260)) { -it / 5 * dir } + fadeOut(tween(180)))
            },
            label = "screen",
        ) { s ->
            when (s) {
                Screen.Home -> HomeScreen(vm)
                Screen.Categories -> CategoriesScreen(vm)
                Screen.Game -> GameScreen(vm)
                Screen.Daily -> DailyScreen(vm)
                Screen.Stats -> StatsScreen(vm)
                Screen.Settings -> SettingsScreen(vm)
                Screen.Custom -> CustomScreen(vm)
            }
        }
    }

    if (vm.showOnboarding) {
        AlertDialog(
            onDismissRequest = { vm.dismissOnboarding() },
            title = { Text("Welcome to Word Safari!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Tip("👆", "Swipe across a word in any direction to circle it.")
                    Tip("🎯", "Prefer tapping? Tap the first letter, then the last.")
                    Tip("💡", "Hints circle a word's first letter. Earn more by solving puzzles.")
                    Tip("📅", "A fresh daily puzzle every day — build your streak!")
                    Tip("🔍", "Letters too small? Choose a bigger text size any time in Settings.")
                }
            },
            confirmButton = { Button(onClick = { vm.dismissOnboarding() }) { Text("Let's play") } },
            dismissButton = {
                TextButton(onClick = {
                    vm.updateSettings { copy(textSize = 1, highContrast = true) }
                    vm.dismissOnboarding()
                }) { Text("Larger text") }
            },
        )
    }
}

@Composable
private fun Tip(emoji: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Text(emoji, fontSize = 20.sp) }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
