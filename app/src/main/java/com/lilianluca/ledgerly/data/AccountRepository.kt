package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAll(): Flow<List<Account>>
}
