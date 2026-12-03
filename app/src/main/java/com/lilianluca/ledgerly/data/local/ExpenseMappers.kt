package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Expense

fun TransactionEntity.toModel(): Expense = Expense(
    id = id,
    amount = amount,
    description = description,
    category = requireNotNull(category),
    date = date
)
