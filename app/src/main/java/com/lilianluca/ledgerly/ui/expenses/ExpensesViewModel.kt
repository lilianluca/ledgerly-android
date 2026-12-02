package com.lilianluca.ledgerly.ui.expenses

import androidx.lifecycle.ViewModel
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Expense
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ExpensesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    private var nextId = 1

    fun addExpense() {
        val expense = Expense(
            id = nextId,
            amount = 159.81,
            description = "Test expense",
            category = Category.entries.random(),
            date = LocalDate.now()
        )
        _uiState.update { it.copy(expenses = it.expenses + expense) }
        nextId++
    }

    fun deleteExpense(id: Int) {
        _uiState.update { state ->
            state.copy(expenses = state.expenses.filterNot { it.id == id })
        }
    }
}
