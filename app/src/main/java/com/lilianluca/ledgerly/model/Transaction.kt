package com.lilianluca.ledgerly.model

import java.time.LocalDate

data class Transaction(
    val id: Long,
    val amount: Long,
    val description: String,
    val category: Category?,
    val date: LocalDate,
    val type: TransactionType,
    val accountId: Long,
    val toAccountId: Long? = null
) {
    init {
        require(amount > 0) { "Amount must be a positive number" }
        require(type != TransactionType.EXPENSE || category != null) {
            "Expense must have a category"
        }
        if (type == TransactionType.TRANSFER) {
            require(toAccountId != null && toAccountId != accountId) {
                "Transfer must go to a different account"
            }
        } else {
            require(toAccountId == null) { "Only a transfer can have a target account" }
        }
    }
}
