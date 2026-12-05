package com.lilianluca.ledgerly.ui.transactions

import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val accountNames: Map<Long, String> = emptyMap()
) {
    val totalSpent = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }
}
