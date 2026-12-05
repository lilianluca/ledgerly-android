package com.lilianluca.ledgerly.ui.transactions

import com.lilianluca.ledgerly.model.Transaction

data class TransactionsUiState(val transactions: List<Transaction> = emptyList()) {
    val sortedTransactions =
        transactions.sortedWith(
            compareByDescending<Transaction> { it.date }.thenByDescending { it.id }
        )
    val totalSpent = transactions.sumOf { it.amount }
}
