package com.lilianluca.ledgerly.ui.statistics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.TransactionRepository
import java.time.YearMonth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class StatisticsViewModel(
    repository: TransactionRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    // The selected month lives in the SavedStateHandle, so it survives Android killing the app
    // in the background. It is stored as text ("2026-12"): YearMonth itself cannot be saved there.
    private val selectedMonth = savedStateHandle.getStateFlow(
        SELECTED_MONTH_KEY,
        YearMonth.now().toString()
    )

    val uiState: StateFlow<StatisticsUiState> = combine(
        repository.observeAll(),
        selectedMonth
    ) { transactions, month ->
        StatisticsUiState(transactions = transactions, selectedMonth = YearMonth.parse(month))
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsUiState()
        )

    fun onPreviousMonth() = shiftMonth(-1)

    fun onNextMonth() = shiftMonth(1)

    private fun shiftMonth(months: Long) {
        val shifted = YearMonth.parse(selectedMonth.value)
            .plusMonths(months)
            .coerceAtMost(YearMonth.now())
        savedStateHandle[SELECTED_MONTH_KEY] = shifted.toString()
    }

    companion object {
        private const val SELECTED_MONTH_KEY = "selected_month"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                StatisticsViewModel(
                    repository = app.transactionRepository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
