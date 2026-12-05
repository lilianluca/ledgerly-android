package com.lilianluca.ledgerly.ui.expenses

import com.lilianluca.ledgerly.model.Transaction

data class ExpensesUiState(val transactions: List<Transaction> = emptyList()) {
    val sortedTransactions =
        transactions.sortedWith(
            compareByDescending<Transaction> { it.date }.thenByDescending { it.id }
        )
    val totalSpent = transactions.sumOf { it.amount }
}
