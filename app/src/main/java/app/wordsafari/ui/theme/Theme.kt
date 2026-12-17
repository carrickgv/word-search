package app.wordsafari.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class AppPalette(
    val id: String,
    val name: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
)

val Palettes = listOf(
    AppPalette("safari", "Safari", Color(0xFFC25E00), Color(0xFF2B8A3E), Color(0xFF1971C2)),
    AppPalette("ocean", "Ocean", Color(0xFF3B5BDB), Color(0xFF0CA678), Color(0xFFF59F00)),
    AppPalette("sunset", "Sunset", Color(0xFFE8590C), Color(0xFFD6336C), Color(0xFF7048E8)),
    AppPalette("forest", "Forest", Color(0xFF2F9E44), Color(0xFF1098AD), Color(0xFFE67700)),
    AppPalette("grape", "Grape", Color(0xFF7048E8), Color(0xFFE64980), Color(0xFF15AABF)),
    AppPalette("rose", "Rose", Color(0xFFC2255C), Color(0xFF5F3DC4), Color(0xFF099268)),
    AppPalette("slate", "Slate", Color(0xFF495057), Color(0xFF1C7ED6), Color(0xFFF08C00)),
)

const val DYNAMIC_PALETTE = "dynamic"

/** Highlighter colours used for found words, cycled in order. */
val HighlightColors = listOf(
    Color(0xFFFFC527), Color(0xFF4DABF7), Color(0xFFFF6B6B), Color(0xFF51CF66), Color(0xFFCC5DE8),
    Color(0xFFFF922B), Color(0xFF22B8CF), Color(0xFFF783AC), Color(0xFF94D82D), Color(0xFF845EF7),
)

data class ExtraColors(val gradientStart: Color, val gradientEnd: Color, val isDark: Boolean)

val LocalExtraColors = staticCompositionLocalOf { ExtraColors(Color.Blue, Color.Magenta, false) }

private fun lightFrom(p: AppPalette): ColorScheme = lightColorScheme(
    primary = p.primary,
    onPrimary = Color.White,
    primaryContainer = lerp(p.primary, Color.White, 0.82f),
    onPrimaryContainer = lerp(p.primary, Color.Black, 0.6f),
    secondary = p.secondary,
    onSecondary = Color.White,
    secondaryContainer = lerp(p.secondary, Color.White, 0.82f),
    onSecondaryContainer = lerp(p.secondary, Color.Black, 0.6f),
    tertiary = p.tertiary,
    onTertiary = Color.White,
    tertiaryContainer = lerp(p.tertiary, Color.White, 0.8f),
    onTertiaryContainer = lerp(p.tertiary, Color.Black, 0.6f),
    background = lerp(p.primary, Color.White, 0.95f),
    surface = lerp(p.primary, Color.White, 0.97f),
    surfaceVariant = lerp(p.primary, Color.White, 0.9f),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = lerp(p.primary, Color.White, 0.96f),
    surfaceContainer = lerp(p.primary, Color.White, 0.93f),
    surfaceContainerHigh = lerp(p.primary, Color.White, 0.9f),
    surfaceContainerHighest = lerp(p.primary, Color.White, 0.87f),
    onBackground = Color(0xFF1A1C22),
    onSurface = Color(0xFF1A1C22),
    onSurfaceVariant = Color(0xFF4A4F5C),
    outline = lerp(p.primary, Color.Gray, 0.7f),
    outlineVariant = lerp(p.primary, Color.White, 0.75f),
)

private fun darkFrom(p: AppPalette): ColorScheme {
    val base = Color(0xFF111318)
    val primary = lerp(p.primary, Color.White, 0.35f)
    return darkColorScheme(
        primary = primary,
        onPrimary = lerp(p.primary, Color.Black, 0.7f),
        primaryContainer = lerp(p.primary, base, 0.55f),
        onPrimaryContainer = lerp(p.primary, Color.White, 0.8f),
        secondary = lerp(p.secondary, Color.White, 0.35f),
        onSecondary = lerp(p.secondary, Color.Black, 0.7f),
        secondaryContainer = lerp(p.secondary, base, 0.6f),
        onSecondaryContainer = lerp(p.secondary, Color.White, 0.8f),
        tertiary = lerp(p.tertiary, Color.White, 0.3f),
        onTertiary = lerp(p.tertiary, Color.Black, 0.7f),
        tertiaryContainer = lerp(p.tertiary, base, 0.6f),
        onTertiaryContainer = lerp(p.tertiary, Color.White, 0.8f),
        background = base,
        surface = lerp(p.primary, base, 0.94f),
        surfaceVariant = lerp(p.primary, base, 0.85f),
        surfaceContainerLowest = Color(0xFF0C0D11),
        surfaceContainerLow = lerp(p.primary, base, 0.93f),
        surfaceContainer = lerp(p.primary, base, 0.9f),
        surfaceContainerHigh = lerp(p.primary, base, 0.86f),
        surfaceContainerHighest = lerp(p.primary, base, 0.82f),
        onBackground = Color(0xFFE6E7EC),
        onSurface = Color(0xFFE6E7EC),
        onSurfaceVariant = Color(0xFFB4B8C4),
        outline = lerp(p.primary, Color.Gray, 0.75f),
        outlineVariant = lerp(p.primary, base, 0.7f),
    )
}

private val AppTypography = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontWeight = FontWeight.Black),
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    )
}

@Composable
fun WordSafariTheme(themeMode: Int, paletteId: String, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val dynamic = paletteId == DYNAMIC_PALETTE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val palette = Palettes.firstOrNull { it.id == paletteId } ?: Palettes.first()
    val scheme = when {
        dynamic && dark -> dynamicDarkColorScheme(context)
        dynamic -> dynamicLightColorScheme(context)
        dark -> darkFrom(palette)
        else -> lightFrom(palette)
    }
    val extra = if (dynamic) {
        ExtraColors(scheme.primary, scheme.tertiary, dark)
    } else {
        ExtraColors(
            gradientStart = if (dark) lerp(palette.primary, Color.Black, 0.25f) else palette.primary,
            gradientEnd = if (dark) lerp(palette.tertiary, Color.Black, 0.35f) else lerp(palette.primary, palette.secondary, 0.65f),
            isDark = dark,
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}
