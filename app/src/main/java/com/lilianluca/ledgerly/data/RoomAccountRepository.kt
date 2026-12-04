package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.AccountDao
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAccountRepository(private val dao: AccountDao) : AccountRepository {
    override fun observeAll(): Flow<List<Account>> =
        dao.observeWithBalance().map { accountsWithBalance ->
            accountsWithBalance.map { it.toModel() }
        }
}
