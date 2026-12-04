package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAll(): Flow<List<Account>>

    suspend fun add(name: String, type: AccountType, initialBalance: Long)
}
