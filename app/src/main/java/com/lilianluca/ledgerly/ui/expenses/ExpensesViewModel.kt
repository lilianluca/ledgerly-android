package com.lilianluca.ledgerly.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.data.ExpenseRepository
import com.lilianluca.ledgerly.data.InMemoryExpenseRepository
import com.lilianluca.ledgerly.model.Category
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpensesViewModel(private val repository: ExpenseRepository) : ViewModel() {
    val uiState: StateFlow<ExpensesUiState> = repository.observeAll()
        .map { expenses -> ExpensesUiState(expenses = expenses) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExpensesUiState()
        )

    fun addExpense() {
        viewModelScope.launch {
            repository.add(
                amount = 159.81,
                description = "Test expense",
                category = Category.entries.random(),
                date = LocalDate.now()
            )
        }
    }

    fun deleteExpense(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ExpensesViewModel(InMemoryExpenseRepository()) }
        }
    }
}
