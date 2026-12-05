package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import kotlinx.coroutines.flow.Flow

// What remove() did, so undo knows how to bring the account back.
enum class AccountRemoval { DELETED, ARCHIVED }

interface AccountRepository {
    fun observeAll(): Flow<List<Account>>

    suspend fun add(name: String, type: AccountType, initialBalance: Long)

    // Only active (not archived) accounts, the same as observeAll.
    suspend fun getById(id: Long): Account?

    suspend fun update(id: Long, name: String, type: AccountType, initialBalance: Long)

    // Names of all accounts, archived ones too: their old transactions still show the name.
    fun observeNames(): Flow<Map<Long, String>>

    // Deletes an account without transactions, archives one with transactions.
    suspend fun remove(id: Long): AccountRemoval

    // Undo of remove(): the account comes back with the same id.
    suspend fun restore(account: Account, removal: AccountRemoval)
}
