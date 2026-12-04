package com.lilianluca.ledgerly.model

const val MAX_ACCOUNT_NAME_LENGTH = 30

data class Account(val id: Long, val name: String, val type: AccountType, val balance: Long)
