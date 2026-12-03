package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Expense

fun ExpenseEntity.toModel(): Expense = Expense(
    id = id,
    amount = amount,
    description = description,
    category = category,
    date = date
)
