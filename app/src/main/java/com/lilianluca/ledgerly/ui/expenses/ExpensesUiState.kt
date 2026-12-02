package com.lilianluca.ledgerly.ui.expenses

import com.lilianluca.ledgerly.model.Expense

data class ExpensesUiState(val expenses: List<Expense> = emptyList()) {
    val sortedExpenses =
        expenses.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })
    val totalSpent = expenses.sumOf { it.amount }
}
