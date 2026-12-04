package com.lilianluca.ledgerly.data.local

import androidx.room.Embedded

data class AccountWithBalance(@Embedded val account: AccountEntity, val balance: Long)
