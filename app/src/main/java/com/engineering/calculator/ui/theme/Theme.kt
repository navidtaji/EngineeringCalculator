package com.engineering.calculator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CalcColors {
    val Background = Color(0xFF0B0E14)
    val Surface = Color(0xFF12161F)
    val SurfaceElevated = Color(0xFF171C28)
    val Border = Color(0xFF232B3C)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    val DigitKey = Color(0xFF1C2230)
    val DigitKeyText = Color(0xFFF1F5F9)

    val SciKey = Color(0xFF131823)
    val SciKeyText = Color(0xFFCBD5E1)

    val OperatorKey = Color(0xFF1D2C4D)
    val OperatorKeyText = Color(0xFF7DB1FF)

    val ClearKey = Color(0xFF331B24)
    val ClearKeyText = Color(0xFFFB7185)

    val EqualsKey = Color(0xFF3B82F6)
    val EqualsKeyText = Color(0xFFFFFFFF)

    val AccentTeal = Color(0xFF2DD4BF)
    val AccentTealContainer = Color(0xFF132F2F)

    val AccentBlue = Color(0xFF60A5FA)
    val ErrorText = Color(0xFFFCA5A5)
    val ErrorContainer = Color(0xFF3B1A22)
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
