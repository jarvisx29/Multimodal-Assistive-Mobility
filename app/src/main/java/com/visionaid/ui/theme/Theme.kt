package com.visionaid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * High-contrast palette for low-vision users. Yellow on black is about 15:1 contrast, white
 * on black 21:1, both far above WCAG AAA (7:1). All sizes are in sp, so they follow the
 * phone's font-size setting.
 */
val SignalYellow = Color(0xFFFFD600)
val AlertRed = Color(0xFFFF5252)
val ActiveGreen = Color(0xFF00E676)

private val HighContrastColors = darkColorScheme(
    primary = SignalYellow,
    onPrimary = Color.Black,
    secondary = Color.White,
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color.White,
    error = AlertRed,
    onError = Color.Black,
)

private val LargeTypography = Typography(
    headlineMedium = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
    titleLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
    bodyLarge = TextStyle(fontSize = 22.sp, lineHeight = 30.sp),
    bodyMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
)

@Composable
fun VisionAidTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = HighContrastColors, typography = LargeTypography, content = content)
}
