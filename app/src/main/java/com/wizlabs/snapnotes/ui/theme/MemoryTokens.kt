package com.wizlabs.snapnotes

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** "Sunset Film" palette (tangerine + slate on warm paper / night slate). Light and dark. */
@Immutable
class MemoryPalette(
    val dark: Boolean,
    val bg: Color, val surface: Color, val surfaceHi: Color, val line: Color,
    val primary: Color, val onPrimary: Color, val accent: Color, val pin: Color,
    val text: Color, val muted: Color, val good: Color, val warn: Color, val bad: Color
)

val LightPalette = MemoryPalette(
    dark = false,
    bg = Color(0xFFFAF7F2), surface = Color(0xFFFFFFFF), surfaceHi = Color(0xFFF3ECE3), line = Color(0xFFE6DDD2),
    primary = Color(0xFFC2410C), onPrimary = Color(0xFFFFFFFF), accent = Color(0xFF0E7490), pin = Color(0xFFEA580C),
    text = Color(0xFF1C232C), muted = Color(0xFF5E6B7A), good = Color(0xFF15803D), warn = Color(0xFFB45309), bad = Color(0xFFDC2626)
)
val DarkPalette = MemoryPalette(
    dark = true,
    bg = Color(0xFF0F141B), surface = Color(0xFF18202A), surfaceHi = Color(0xFF222C38), line = Color(0xFF2E3A48),
    primary = Color(0xFFFB923C), onPrimary = Color(0xFF2A1203), accent = Color(0xFF5EC8E0), pin = Color(0xFFFB923C),
    text = Color(0xFFEEF2F7), muted = Color(0xFF9AA7B6), good = Color(0xFF4ADE80), warn = Color(0xFFFBBF24), bad = Color(0xFFF87171)
)

/** Current palette; set once per composition in [WizTheme]. Reading it anywhere (composition, draw) tracks theme changes. */
object MemoryTheme {
    var palette by mutableStateOf(DarkPalette)
}

// Token getters (kept under the old names so every screen follows the active theme).
val WizNavy: Color get() = MemoryTheme.palette.bg
val WizBar: Color get() = MemoryTheme.palette.surface
val WizPanel: Color get() = MemoryTheme.palette.surface
val WizPanelHi: Color get() = MemoryTheme.palette.surfaceHi
val WizLine: Color get() = MemoryTheme.palette.line
val WizAccent: Color get() = MemoryTheme.palette.primary
val WizOnAccent: Color get() = MemoryTheme.palette.onPrimary
val WizLink: Color get() = MemoryTheme.palette.accent
val WizPin: Color get() = MemoryTheme.palette.pin
val WizText: Color get() = MemoryTheme.palette.text
val WizMuted: Color get() = MemoryTheme.palette.muted
val WizGood: Color get() = MemoryTheme.palette.good
val WizWarn: Color get() = MemoryTheme.palette.warn
val WizBad: Color get() = MemoryTheme.palette.bad

// Camera chrome stays neutral in both themes.
val CamBlack = Color(0xFF000000)
val CamGlass = Color(0x99000000)
val CamAccent = Color(0xFFFB923C)
val CamOnAccent = Color(0xFF2A1203)
val CamMuted = Color(0xFFB7C0CC)

@OptIn(ExperimentalTextApi::class)
private fun outfit(w: Int) = Font(R.font.outfit, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
val Outfit = FontFamily(outfit(400), outfit(500), outfit(600), outfit(700))

private val WizType = Typography(
    displaySmall = TextStyle(fontFamily = Outfit, fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp),
    headlineSmall = TextStyle(fontFamily = Outfit, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Outfit, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Outfit, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Outfit, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
)

private val WizShapes = Shapes(
    small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp), extraLarge = RoundedCornerShape(28.dp)
)

private fun scheme(p: MemoryPalette) =
    if (p.dark) darkColorScheme(
        primary = p.primary, onPrimary = p.onPrimary, primaryContainer = p.surfaceHi, onPrimaryContainer = p.text,
        secondary = p.accent, background = p.bg, onBackground = p.text, surface = p.surface, onSurface = p.text,
        surfaceVariant = p.surfaceHi, onSurfaceVariant = p.muted, surfaceContainer = p.surface,
        surfaceContainerHigh = p.surfaceHi, surfaceContainerLow = p.bg, outline = p.line, error = p.bad
    ) else lightColorScheme(
        primary = p.primary, onPrimary = p.onPrimary, primaryContainer = p.surfaceHi, onPrimaryContainer = p.text,
        secondary = p.accent, background = p.bg, onBackground = p.text, surface = p.surface, onSurface = p.text,
        surfaceVariant = p.surfaceHi, onSurfaceVariant = p.muted, surfaceContainer = p.surface,
        surfaceContainerHigh = p.surfaceHi, surfaceContainerLow = p.bg, outline = p.line, error = p.bad
    )

@Composable
fun WizTheme(content: @Composable () -> Unit) {
    val p = if (isSystemInDarkTheme()) DarkPalette else LightPalette
    if (MemoryTheme.palette !== p) MemoryTheme.palette = p
    val act = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    androidx.compose.runtime.SideEffect { act?.let { WizEdgeToEdge.apply(it, p.dark) } }
    MaterialTheme(colorScheme = scheme(p), typography = WizType, shapes = WizShapes, content = content)
}
