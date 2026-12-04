package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.AccountDao
import com.lilianluca.ledgerly.data.local.AccountEntity
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.MAX_ACCOUNT_NAME_LENGTH
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAccountRepository(private val dao: AccountDao) : AccountRepository {
    override fun observeAll(): Flow<List<Account>> =
        dao.observeWithBalance().map { accountsWithBalance ->
            accountsWithBalance.map { it.toModel() }
        }

    override suspend fun add(name: String, type: AccountType, initialBalance: Long) {
        require(name.isNotBlank()) { "Account name must not be blank" }
        require(name.length <= MAX_ACCOUNT_NAME_LENGTH) {
            "Account name too long: ${name.length} > $MAX_ACCOUNT_NAME_LENGTH"
        }

        val entity = AccountEntity(
            name = name,
            type = type,
            initialBalance = initialBalance
        )
        dao.insert(entity)
    }
}
