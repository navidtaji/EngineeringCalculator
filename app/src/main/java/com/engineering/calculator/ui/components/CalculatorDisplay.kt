package com.engineering.calculator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.engineering.calculator.math.MathEngine
import com.engineering.calculator.ui.CalculatorUiState
import com.engineering.calculator.ui.theme.CalcColors

@Composable
fun CalculatorDisplay(
    state: CalculatorUiState,
    onCycleAngleMode: () -> Unit,
    onCycleNotationMode: () -> Unit,
    onToggleHistory: () -> Unit,
    onToggleScientific: () -> Unit,
    onCopyResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exprScroll = rememberScrollState()
    LaunchedEffect(state.expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }

    val unclosedCount = MathEngine.countUnclosedParens(state.expression)
    val expressionFontSize = when {
        state.expression.length <= 10 -> 46.sp
        state.expression.length <= 16 -> 36.sp
        state.expression.length <= 24 -> 28.sp
        else -> 24.sp
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(CalcColors.Surface)
            .border(
                width = 1.dp,
                color = CalcColors.Border,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top status/mode toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModePill(
                    text = state.angleMode.label,
                    active = true,
                    onClick = onCycleAngleMode
                )
                ModePill(
                    text = state.notationMode.label,
                    active = state.notationMode.label != "NORM",
                    onClick = onCycleNotationMode
                )
                if (state.hasMemory) {
                    ModePill(
                        text = "M",
                        active = true,
                        onClick = {}
                    )
                }
                if (state.isSecondMode) {
                    ModePill(
                        text = "2nd",
                        active = true,
                        onClick = {}
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(
                    visible = state.expression.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = onCopyResult,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "کپی نتیجه",
                            tint = if (state.copiedBannerVisible) CalcColors.AccentTeal else CalcColors.TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleHistory,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "تاریخچه",
                        tint = if (state.history.isNotEmpty()) CalcColors.TextPrimary else CalcColors.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = onToggleScientific,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (state.isScientificExpanded) {
                            Icons.Rounded.KeyboardArrowUp
                        } else {
                            Icons.Rounded.KeyboardArrowDown
                        },
                        contentDescription = "پنل مهندسی",
                        tint = CalcColors.TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Main expression & live preview area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.End
        ) {
            AnimatedVisibility(
                visible = state.copiedBannerVisible,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CalcColors.AccentTealContainer)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "کپی شد",
                        color = CalcColors.AccentTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.expression.ifEmpty { "0" },
                        color = if (state.expression.isEmpty()) CalcColors.TextMuted else CalcColors.TextPrimary,
                        fontSize = expressionFontSize,
                        fontWeight = if (state.justEvaluated) FontWeight.SemiBold else FontWeight.Normal,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        letterSpacing = (-0.5).sp
                    )
                    if (unclosedCount > 0) {
                        Text(
                            text = ")".repeat(unclosedCount),
                            color = CalcColors.TextMuted.copy(alpha = 0.55f),
                            fontSize = expressionFontSize,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                when {
                    state.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CalcColors.ErrorContainer)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = state.errorMessage,
                                color = CalcColors.ErrorText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    state.previewResult.isNotEmpty() -> {
                        Text(
                            text = "= ${state.previewResult}",
                            color = CalcColors.AccentBlue,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    state.lastAnswer != 0.0 -> {
                        Text(
                            text = "Ans ${MathEngine.formatNumber(state.lastAnswer, state.notationMode)}",
                            color = CalcColors.TextMuted,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    text: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val bg: Color = if (active) CalcColors.AccentTealContainer else CalcColors.SurfaceElevated
    val fg: Color = if (active) CalcColors.AccentTeal else CalcColors.TextSecondary
    val borderColor: Color = if (active) CalcColors.AccentTeal.copy(alpha = 0.35f) else CalcColors.Border

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
    }
}
