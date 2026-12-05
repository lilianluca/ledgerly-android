package com.lilianluca.ledgerly.ui.transactions

import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val accountNames: Map<Long, String> = emptyMap()
) {
    val totalSpent = transactions
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }

    // groupBy keeps the order of the list, which is already sorted from the newest day.
    val transactionsByDay: Map<LocalDate, List<Transaction>> = transactions.groupBy { it.date }
}
