package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Transaction

fun TransactionEntity.toModel(): Transaction = Transaction(
    id = id,
    amount = amount,
    description = description,
    category = category,
    date = date,
    type = type,
    accountId = accountId,
    toAccountId = toAccountId
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    description = description,
    category = category,
    date = date,
    type = type,
    accountId = accountId,
    toAccountId = toAccountId
)
