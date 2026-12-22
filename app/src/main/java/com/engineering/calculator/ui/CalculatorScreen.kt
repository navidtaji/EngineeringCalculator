package com.engineering.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.engineering.calculator.ui.components.CalculatorDisplay
import com.engineering.calculator.ui.components.CalculatorKeypad
import com.engineering.calculator.ui.components.HistorySheet
import com.engineering.calculator.ui.theme.CalcColors
import kotlinx.coroutines.delay

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.copiedBannerVisible) {
        if (state.copiedBannerVisible) {
            delay(1600)
            viewModel.onSetCopiedBanner(false)
        }
    }

    // Keep math display and keypad LTR even on RTL (Persian) devices
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CalcColors.Background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            CalculatorDisplay(
                state = state,
                onCycleAngleMode = viewModel::onCycleAngleMode,
                onCycleNotationMode = viewModel::onCycleNotationMode,
                onToggleHistory = { viewModel.onShowHistory(true) },
                onToggleScientific = viewModel::onToggleScientificPanel,
                onCopyResult = {
                    val toCopy = state.previewResult.ifEmpty { state.expression }
                    if (toCopy.isNotBlank()) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Calculator Result", toCopy))
                        viewModel.onSetCopiedBanner(true)
                    }
                },
                modifier = Modifier.weight(if (state.isScientificExpanded) 0.31f else 0.40f)
            )

            CalculatorKeypad(
                state = state,
                onDigit = viewModel::onDigit,
                onDecimal = viewModel::onDecimalPoint,
                onOperator = viewModel::onOperator,
                onFunction = viewModel::onFunction,
                onConstant = viewModel::onConstant,
                onSmartParen = viewModel::onSmartParenthesis,
                onToggleSign = viewModel::onToggleSign,
                onReciprocal = viewModel::onReciprocal,
                onClear = viewModel::onClear,
                onBackspace = viewModel::onBackspace,
                onEquals = viewModel::onEquals,
                onToggleSecond = viewModel::onToggleSecondMode,
                onToggleHyp = viewModel::onToggleHyperbolic,
                onMemoryClear = viewModel::onMemoryClear,
                onMemoryRecall = viewModel::onMemoryRecall,
                onMemoryAdd = viewModel::onMemoryAdd,
                onMemorySubtract = viewModel::onMemorySubtract,
                modifier = Modifier.weight(if (state.isScientificExpanded) 0.69f else 0.60f)
            )
        }
    }

    if (state.showHistorySheet) {
        HistorySheet(
            history = state.history,
            onDismiss = { viewModel.onShowHistory(false) },
            onClearHistory = viewModel::onClearHistory,
            onReuseEntry = viewModel::onReuseHistory
        )
    }
}
