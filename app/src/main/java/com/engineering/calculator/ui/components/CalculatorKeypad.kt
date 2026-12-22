package com.engineering.calculator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.engineering.calculator.ui.CalculatorUiState
import com.engineering.calculator.ui.theme.CalcColors

private enum class KeyStyle {
    DIGIT, SCIENTIFIC, OPERATOR, CLEAR, EQUALS, ACTIVE_TOGGLE
}

@Composable
fun CalculatorKeypad(
    state: CalculatorUiState,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onSmartParen: () -> Unit,
    onToggleSign: () -> Unit,
    onReciprocal: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onToggleSecond: () -> Unit,
    onToggleHyp: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 8.dp
    val second = state.isSecondMode
    val hyp = state.isHyperbolic

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Collapsible Engineering Scientific Panel
        AnimatedVisibility(
            visible = state.isScientificExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                // Memory row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    CalcKey("MC", KeyStyle.SCIENTIFIC, height = 38.dp, fontSize = 12.sp, onClick = onMemoryClear)
                    CalcKey("MR", if (state.hasMemory) KeyStyle.ACTIVE_TOGGLE else KeyStyle.SCIENTIFIC, height = 38.dp, fontSize = 12.sp, onClick = onMemoryRecall)
                    CalcKey("M+", KeyStyle.SCIENTIFIC, height = 38.dp, fontSize = 12.sp, onClick = onMemoryAdd)
                    CalcKey("M−", KeyStyle.SCIENTIFIC, height = 38.dp, fontSize = 12.sp, onClick = onMemorySubtract)
                    CalcKey("Ans", KeyStyle.SCIENTIFIC, height = 38.dp, fontSize = 12.sp, onClick = { onConstant("Ans") })
                }

                // Sci Row 1: 2nd, hyp, trig
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    CalcKey(
                        label = "2nd",
                        style = if (second) KeyStyle.ACTIVE_TOGGLE else KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 13.sp,
                        onClick = onToggleSecond
                    )
                    CalcKey(
                        label = "hyp",
                        style = if (hyp) KeyStyle.ACTIVE_TOGGLE else KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 13.sp,
                        onClick = onToggleHyp
                    )

                    val sinLabel = when {
                        hyp && second -> "sinh⁻¹"
                        hyp -> "sinh"
                        second -> "sin⁻¹"
                        else -> "sin"
                    }
                    val cosLabel = when {
                        hyp && second -> "cosh⁻¹"
                        hyp -> "cosh"
                        second -> "cos⁻¹"
                        else -> "cos"
                    }
                    val tanLabel = when {
                        hyp && second -> "tanh⁻¹"
                        hyp -> "tanh"
                        second -> "tan⁻¹"
                        else -> "tan"
                    }
                    CalcKey(sinLabel, KeyStyle.SCIENTIFIC, height = 46.dp, fontSize = if (hyp && second) 12.sp else 14.sp) {
                        onFunction(
                            when {
                                hyp && second -> "asinh("
                                hyp -> "sinh("
                                second -> "sin⁻¹("
                                else -> "sin("
                            }
                        )
                    }
                    CalcKey(cosLabel, KeyStyle.SCIENTIFIC, height = 46.dp, fontSize = if (hyp && second) 12.sp else 14.sp) {
                        onFunction(
                            when {
                                hyp && second -> "acosh("
                                hyp -> "cosh("
                                second -> "cos⁻¹("
                                else -> "cos("
                            }
                        )
                    }
                    CalcKey(tanLabel, KeyStyle.SCIENTIFIC, height = 46.dp, fontSize = if (hyp && second) 12.sp else 14.sp) {
                        onFunction(
                            when {
                                hyp && second -> "atanh("
                                hyp -> "tanh("
                                second -> "tan⁻¹("
                                else -> "tan("
                            }
                        )
                    }
                }

                // Sci Row 2: roots, logs, powers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    CalcKey(
                        label = if (second) "eˣ" else "ln",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 14.sp
                    ) { onFunction(if (second) "exp(" else "ln(") }

                    CalcKey(
                        label = if (second) "10ˣ" else "log",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 14.sp
                    ) { onFunction(if (second) "10^(" else "log(") }

                    CalcKey(
                        label = if (second) "∛x" else "√x",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 15.sp
                    ) { onFunction(if (second) "∛(" else "√(") }

                    CalcKey(
                        label = if (second) "x³" else "x²",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 15.sp
                    ) { onFunction(if (second) "³" else "²") }

                    CalcKey(
                        label = if (second) "ⁿ√x" else "xʸ",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 15.sp
                    ) { onOperator(if (second) "ⁿ√" else "^") }
                }

                // Sci Row 3: constants & extra engineering funcs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    CalcKey(
                        label = if (second) "1/x" else "x!",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 14.sp
                    ) { if (second) onReciprocal() else onFunction("!") }

                    CalcKey(
                        label = if (second) "|x|" else "mod",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 13.sp
                    ) { if (second) onFunction("abs(") else onOperator("mod") }

                    CalcKey(
                        label = if (second) "log₂" else "π",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 15.sp
                    ) { if (second) onFunction("log₂(") else onConstant("π") }

                    CalcKey(
                        label = if (second) "EE" else "e",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 15.sp
                    ) { if (second) onFunction("E") else onConstant("e") }

                    CalcKey(
                        label = if (second) "±" else "1/x",
                        style = KeyStyle.SCIENTIFIC,
                        height = 46.dp,
                        fontSize = 14.sp
                    ) { if (second) onToggleSign() else onReciprocal() }
                }
            }
        }

        // Standard Numeric & Operator Keypad (fills remaining space nicely)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalcKey("AC", KeyStyle.CLEAR, fillHeight = true, fontSize = 18.sp, onClick = onClear)
                CalcKey("( )", KeyStyle.OPERATOR, fillHeight = true, fontSize = 18.sp, onClick = onSmartParen)
                CalcKey("%", KeyStyle.OPERATOR, fillHeight = true, fontSize = 20.sp, onClick = { onFunction("%") })
                CalcKey("÷", KeyStyle.OPERATOR, fillHeight = true, fontSize = 26.sp, onClick = { onOperator("÷") })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalcKey("7", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("7") })
                CalcKey("8", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("8") })
                CalcKey("9", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("9") })
                CalcKey("×", KeyStyle.OPERATOR, fillHeight = true, fontSize = 26.sp, onClick = { onOperator("×") })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalcKey("4", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("4") })
                CalcKey("5", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("5") })
                CalcKey("6", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("6") })
                CalcKey("−", KeyStyle.OPERATOR, fillHeight = true, fontSize = 26.sp, onClick = { onOperator("−") })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalcKey("1", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("1") })
                CalcKey("2", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("2") })
                CalcKey("3", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("3") })
                CalcKey("+", KeyStyle.OPERATOR, fillHeight = true, fontSize = 26.sp, onClick = { onOperator("+") })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                CalcKey("0", KeyStyle.DIGIT, fillHeight = true, fontSize = 24.sp, onClick = { onDigit("0") })
                CalcKey(".", KeyStyle.DIGIT, fillHeight = true, fontSize = 26.sp, onClick = onDecimal)
                BackspaceKey(fillHeight = true, onClick = onBackspace)
                CalcKey("=", KeyStyle.EQUALS, fillHeight = true, fontSize = 28.sp, onClick = onEquals)
            }
        }
    }
}

@Composable
private fun RowScope.CalcKey(
    label: String,
    style: KeyStyle,
    height: Dp = 56.dp,
    fillHeight: Boolean = false,
    fontSize: TextUnit = 18.sp,
    weight: Float = 1f,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 70),
        label = "keyScale"
    )

    val (bg, fg, borderColor) = when (style) {
        KeyStyle.DIGIT -> Triple(CalcColors.DigitKey, CalcColors.DigitKeyText, CalcColors.Border.copy(alpha = 0.7f))
        KeyStyle.SCIENTIFIC -> Triple(CalcColors.SciKey, CalcColors.SciKeyText, CalcColors.Border.copy(alpha = 0.5f))
        KeyStyle.OPERATOR -> Triple(CalcColors.OperatorKey, CalcColors.OperatorKeyText, CalcColors.OperatorKeyText.copy(alpha = 0.16f))
        KeyStyle.CLEAR -> Triple(CalcColors.ClearKey, CalcColors.ClearKeyText, CalcColors.ClearKeyText.copy(alpha = 0.18f))
        KeyStyle.EQUALS -> Triple(CalcColors.EqualsKey, CalcColors.EqualsKeyText, Color.Transparent)
        KeyStyle.ACTIVE_TOGGLE -> Triple(CalcColors.AccentTealContainer, CalcColors.AccentTeal, CalcColors.AccentTeal.copy(alpha = 0.5f))
    }

    val shape = RoundedCornerShape(16.dp)
    val sizeModifier = if (fillHeight) {
        Modifier.fillMaxHeight()
    } else {
        Modifier.height(height)
    }

    Box(
        modifier = Modifier
            .weight(weight)
            .then(sizeModifier)
            .scale(scale)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = rememberRipple(color = fg.copy(alpha = 0.25f)),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = fontSize,
            fontWeight = when (style) {
                KeyStyle.DIGIT, KeyStyle.EQUALS, KeyStyle.OPERATOR -> FontWeight.Medium
                else -> FontWeight.Normal
            },
            fontFamily = if (style == KeyStyle.DIGIT) FontFamily.Monospace else FontFamily.SansSerif,
            maxLines = 1
        )
    }
}

@Composable
private fun RowScope.BackspaceKey(
    fillHeight: Boolean = false,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 70),
        label = "backspaceScale"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .weight(1f)
            .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier.height(56.dp))
            .scale(scale)
            .clip(shape)
            .background(CalcColors.DigitKey)
            .border(1.dp, CalcColors.Border.copy(alpha = 0.7f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = rememberRipple(color = CalcColors.TextSecondary.copy(alpha = 0.25f)),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = "پاک کردن یک کاراکتر",
            tint = CalcColors.TextSecondary
        )
    }
}
