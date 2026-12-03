package com.lilianluca.ledgerly.model

import java.time.LocalDate

data class Expense(
    val id: Long,
    val amount: Long,
    val description: String,
    val category: Category,
    val date: LocalDate
) {
    init {
        require(amount > 0) { "Amount must be a positive number" }
    }
}
