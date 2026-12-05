package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction

// The table stores only category_id; the caller passes all categories so the transaction
// gets the whole Category (name, icon, color) the screens need.
fun TransactionEntity.toModel(categories: Map<Long, Category>): Transaction = Transaction(
    id = id,
    amount = amount,
    description = description,
    category = categoryId?.let { categories[it] },
    date = date,
    type = type,
    accountId = accountId,
    toAccountId = toAccountId
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    description = description,
    categoryId = category?.id,
    date = date,
    type = type,
    accountId = accountId,
    toAccountId = toAccountId
)
