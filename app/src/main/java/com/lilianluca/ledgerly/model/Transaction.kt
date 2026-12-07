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
        when (type) {
            TransactionType.EXPENSE -> require(category?.type == CategoryType.EXPENSE) {
                "Expense must have an expense category"
            }
            // Optional: income saved before income had categories has none.
            TransactionType.INCOME -> require(
                category == null || category.type == CategoryType.INCOME
            ) {
                "Income can only have an income category"
            }
            TransactionType.TRANSFER -> require(category == null) { "Transfer has no category" }
            TransactionType.INVESTMENT -> require(category == null) {
                "Investment has no category"
            }
            TransactionType.REFUND -> require(category?.type == CategoryType.EXPENSE) {
                "Refund must have an expense category"
            }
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
