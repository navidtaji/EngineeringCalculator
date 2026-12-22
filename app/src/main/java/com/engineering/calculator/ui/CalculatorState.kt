package com.engineering.calculator.ui

import com.engineering.calculator.math.AngleMode
import com.engineering.calculator.math.NotationMode

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val angleMode: AngleMode
)

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorMessage: String? = null,
    val angleMode: AngleMode = AngleMode.DEG,
    val notationMode: NotationMode = NotationMode.NORM,
    val isSecondMode: Boolean = false,
    val isHyperbolic: Boolean = false,
    val isScientificExpanded: Boolean = true,
    val justEvaluated: Boolean = false,
    val lastAnswer: Double = 0.0,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val showHistorySheet: Boolean = false,
    val copiedBannerVisible: Boolean = false
)
