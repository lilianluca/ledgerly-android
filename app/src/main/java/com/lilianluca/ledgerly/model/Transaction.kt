package com.lilianluca.ledgerly.model

import java.time.LocalDate

data class Transaction(
    val id: Long,
    val amount: Long,
    val description: String,
    val category: Category?,
    val date: LocalDate,
    val type: TransactionType,
    val accountId: Long
) {
    init {
        require(amount > 0) { "Amount must be a positive number" }
        require(type != TransactionType.EXPENSE || category != null) {
            "Expense must have a category"
        }
    }
}
