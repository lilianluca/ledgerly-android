package com.lilianluca.ledgerly.model

const val MAX_ACCOUNT_NAME_LENGTH = 30

data class Account(
    val id: Long,
    val name: String,
    val type: AccountType,
    // The current balance: initialBalance plus all transactions of the account.
    val balance: Long,
    // Needed only by the edit form; screens that just show accounts can leave it out.
    val initialBalance: Long = 0
)
