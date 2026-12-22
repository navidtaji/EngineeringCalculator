package com.engineering.calculator.ui

import androidx.lifecycle.ViewModel
import com.engineering.calculator.math.AngleMode
import com.engineering.calculator.math.EvalResult
import com.engineering.calculator.math.MathEngine
import com.engineering.calculator.math.NotationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var nextHistoryId = 1L

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base == "0" && digit != ".") digit else base + digit
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onDecimalPoint() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "0" else state.expression
            val lastNumberSegment = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastNumberSegment.contains('.')) {
                return@update state
            }
            val next = when {
                base.isEmpty() || !base.last().isDigit() -> "${base}0."
                else -> "$base."
            }
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            val base = state.expression
            val isBinaryReplacement = op in listOf("+", "−", "×", "÷", "^", "mod", "ⁿ√")
            val next = when {
                base.isEmpty() && op == "−" -> "−"
                base.isEmpty() && isBinaryReplacement -> return@update state
                isBinaryReplacement && base.isNotEmpty() && isTrailingBinaryOperator(base) -> {
                    if (op == "−" && !base.endsWith("−") && !base.endsWith("+")) {
                        base + op
                    } else {
                        replaceTrailingOperator(base, op)
                    }
                }
                else -> base + op
            }
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onFunction(token: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated && shouldReplaceAfterEval(token)) "" else state.expression
            val next = base + token
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onConstant(symbol: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + symbol, justEvaluated = false, errorMessage = null))
        }
    }

    fun onSmartParenthesis() {
        _uiState.update { state ->
            val expr = if (state.justEvaluated) "" else state.expression
            val unclosed = MathEngine.countUnclosedParens(expr)
            val last = expr.lastOrNull()
            val canClose = unclosed > 0 && last != null &&
                (last.isDigit() || last == ')' || last == '!' || last == '%' || last == 'π' || last == 'e' || expr.endsWith("Ans"))
            val next = expr + if (canClose) ")" else "("
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            val next = when {
                expr.isEmpty() -> "−"
                expr.startsWith("−(") && expr.endsWith(")") -> expr.removePrefix("−(").removeSuffix(")")
                expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' } -> expr.drop(1)
                expr.all { it.isDigit() || it == '.' } -> "−$expr"
                else -> "−($expr)"
            }
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onReciprocal() {
        _uiState.update { state ->
            val expr = state.expression
            val next = if (expr.isEmpty()) "1÷(" else "1÷($expr)"
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                previewResult = "",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            val next = if (state.justEvaluated) "" else MathEngine.smartBackspace(state.expression)
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            if (state.expression.isBlank()) return@update state
            val unclosed = MathEngine.countUnclosedParens(state.expression)
            val closedExpr = if (unclosed > 0) {
                state.expression + ")".repeat(unclosed)
            } else {
                state.expression
            }

            when (
                val result = MathEngine.evaluate(
                    rawExpression = closedExpr,
                    angleMode = state.angleMode,
                    notationMode = state.notationMode,
                    lastAnswer = state.lastAnswer,
                    autoCloseParens = true
                )
            ) {
                is EvalResult.Success -> {
                    val entry = HistoryEntry(
                        id = nextHistoryId++,
                        expression = closedExpr,
                        result = result.formatted,
                        angleMode = state.angleMode
                    )
                    val rawResultForNext = result.formatted.replace(",", "")
                    state.copy(
                        expression = rawResultForNext,
                        previewResult = "",
                        errorMessage = null,
                        justEvaluated = true,
                        lastAnswer = result.value,
                        history = (listOf(entry) + state.history).take(50)
                    )
                }
                is EvalResult.Error -> {
                    state.copy(errorMessage = result.message, previewResult = "")
                }
            }
        }
    }

    fun onCycleAngleMode() {
        _uiState.update { state ->
            val nextMode = when (state.angleMode) {
                AngleMode.DEG -> AngleMode.RAD
                AngleMode.RAD -> AngleMode.GRAD
                AngleMode.GRAD -> AngleMode.DEG
            }
            recalculate(state.copy(angleMode = nextMode))
        }
    }

    fun onCycleNotationMode() {
        _uiState.update { state ->
            val nextMode = when (state.notationMode) {
                NotationMode.NORM -> NotationMode.ENG
                NotationMode.ENG -> NotationMode.SCI
                NotationMode.SCI -> NotationMode.NORM
            }
            val updated = recalculate(state.copy(notationMode = nextMode))
            if (state.justEvaluated) {
                val formatted = MathEngine.formatNumber(state.lastAnswer, nextMode)
                updated.copy(expression = formatted.replace(",", ""), previewResult = "")
            } else {
                updated
            }
        }
    }

    fun onToggleSecondMode() {
        _uiState.update { it.copy(isSecondMode = !it.isSecondMode) }
    }

    fun onToggleHyperbolic() {
        _uiState.update { it.copy(isHyperbolic = !it.isHyperbolic) }
    }

    fun onToggleScientificPanel() {
        _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
    }

    fun onMemoryClear() {
        _uiState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
    }

    fun onMemoryRecall() {
        _uiState.update { state ->
            if (!state.hasMemory) return@update state
            val memText = MathEngine.formatNumber(state.memoryValue, NotationMode.NORM).replace(",", "")
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + memText, justEvaluated = false, errorMessage = null))
        }
    }

    fun onMemoryAdd() = applyMemoryDelta(sign = 1.0)

    fun onMemorySubtract() = applyMemoryDelta(sign = -1.0)

    private fun applyMemoryDelta(sign: Double) {
        _uiState.update { state ->
            val candidate = if (state.expression.isBlank()) {
                state.lastAnswer
            } else {
                when (
                    val res = MathEngine.evaluate(
                        state.expression,
                        state.angleMode,
                        state.notationMode,
                        state.lastAnswer
                    )
                ) {
                    is EvalResult.Success -> res.value
                    is EvalResult.Error -> return@update state.copy(errorMessage = res.message)
                }
            }
            val newMem = state.memoryValue + sign * candidate
            state.copy(memoryValue = newMem, hasMemory = newMem != 0.0)
        }
    }

    fun onShowHistory(show: Boolean) {
        _uiState.update { it.copy(showHistorySheet = show) }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun onReuseHistory(entry: HistoryEntry, useResultOnly: Boolean) {
        _uiState.update { state ->
            val text = if (useResultOnly) entry.result.replace(",", "") else entry.expression
            recalculate(
                state.copy(
                    expression = text,
                    showHistorySheet = false,
                    justEvaluated = useResultOnly,
                    errorMessage = null
                )
            )
        }
    }

    fun onSetCopiedBanner(visible: Boolean) {
        _uiState.update { it.copy(copiedBannerVisible = visible) }
    }

    private fun recalculate(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(previewResult = "", errorMessage = null)
        }
        return when (
            val result = MathEngine.evaluate(
                rawExpression = state.expression,
                angleMode = state.angleMode,
                notationMode = state.notationMode,
                lastAnswer = state.lastAnswer,
                autoCloseParens = true
            )
        ) {
            is EvalResult.Success -> {
                val plainExpr = state.expression.replace(",", "")
                val plainFormatted = result.formatted.replace(",", "")
                val showPreview = plainExpr != plainFormatted
                state.copy(previewResult = if (showPreview) result.formatted else "", errorMessage = null)
            }
            is EvalResult.Error -> {
                // Keep typing smooth without noisy errors during incomplete input
                state.copy(previewResult = "")
            }
        }
    }

    private fun shouldReplaceAfterEval(token: String): Boolean {
        return token != "!" && token != "%" && token != "²" && token != "³"
    }

    private fun isTrailingBinaryOperator(expr: String): Boolean {
        val last = expr.lastOrNull() ?: return false
        return last in listOf('+', '−', '×', '÷', '^') || expr.endsWith("mod") || expr.endsWith("ⁿ√")
    }

    private fun replaceTrailingOperator(expr: String, replacement: String): String {
        val stripped = when {
            expr.endsWith("mod") -> expr.dropLast(3)
            expr.endsWith("ⁿ√") -> expr.dropLast(2)
            else -> expr.dropLast(1)
        }
        return stripped + replacement
    }
}
