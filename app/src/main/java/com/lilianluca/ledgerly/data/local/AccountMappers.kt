package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Account

fun AccountWithBalance.toModel(): Account = Account(
    id = account.id,
    name = account.name,
    type = account.type,
    balance = balance,
    initialBalance = account.initialBalance
)
