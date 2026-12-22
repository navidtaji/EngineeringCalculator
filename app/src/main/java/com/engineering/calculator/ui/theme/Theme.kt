package com.engineering.calculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CalcColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF000000)
    val SurfaceElevated = Color(0xFF0E0E0E)
    val Border = Color(0xFF1E1E1E)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF6B7280)

    val DigitKey = Color(0xFF121212)
    val DigitKeyText = Color(0xFFF8FAFC)

    val SciKey = Color(0xFF080808)
    val SciKeyText = Color(0xFFD4D4D8)

    val OperatorKey = Color(0xFF101C36)
    val OperatorKeyText = Color(0xFF7DB1FF)

    val ClearKey = Color(0xFF260D14)
    val ClearKeyText = Color(0xFFFB7185)

    val EqualsKey = Color(0xFF2563EB)
    val EqualsKeyText = Color(0xFFFFFFFF)

    val AccentTeal = Color(0xFF2DD4BF)
    val AccentTealContainer = Color(0xFF072624)

    val AccentBlue = Color(0xFF60A5FA)
    val ErrorText = Color(0xFFFCA5A5)
    val ErrorContainer = Color(0xFF260D14)
}

private val DarkColorScheme = darkColorScheme(
    primary = CalcColors.EqualsKey,
    onPrimary = CalcColors.EqualsKeyText,
    secondary = CalcColors.AccentTeal,
    onSecondary = Color(0xFF042F2E),
    background = CalcColors.Background,
    onBackground = CalcColors.TextPrimary,
    surface = CalcColors.Surface,
    onSurface = CalcColors.TextPrimary,
    surfaceVariant = CalcColors.SurfaceElevated,
    onSurfaceVariant = CalcColors.TextSecondary,
    error = CalcColors.ErrorText,
    errorContainer = CalcColors.ErrorContainer,
    outline = CalcColors.Border
)

@Composable
fun EngineeringCalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
