package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.AccountDao
import com.lilianluca.ledgerly.data.local.AccountEntity
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.MAX_ACCOUNT_NAME_LENGTH
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class RoomAccountRepository(private val dao: AccountDao) : AccountRepository {
    override fun observeAll(): Flow<List<Account>> =
        dao.observeWithBalance().map { accountsWithBalance ->
            accountsWithBalance.map { it.toModel() }
        }

    override suspend fun add(name: String, type: AccountType, initialBalance: Long) {
        requireValidName(name)

        val entity = AccountEntity(
            name = name,
            type = type,
            initialBalance = initialBalance
        )
        dao.insert(entity)
    }

    // The balance is computed by the same query as the list, so it is not duplicated here.
    override suspend fun getById(id: Long): Account? = observeAll().first().find { it.id == id }

    override suspend fun update(id: Long, name: String, type: AccountType, initialBalance: Long) {
        requireValidName(name)
        dao.update(id = id, name = name, type = type, initialBalance = initialBalance)
    }

    override fun observeNames(): Flow<Map<Long, String>> =
        dao.observeNames().map { names -> names.associate { it.id to it.name } }

    override suspend fun remove(id: Long): AccountRemoval =
        if (dao.deleteOrArchive(id)) AccountRemoval.ARCHIVED else AccountRemoval.DELETED

    override suspend fun restore(account: Account, removal: AccountRemoval) {
        when (removal) {
            AccountRemoval.ARCHIVED -> dao.setArchived(account.id, archived = false)
            AccountRemoval.DELETED -> dao.insert(
                AccountEntity(
                    id = account.id,
                    name = account.name,
                    type = account.type,
                    initialBalance = account.initialBalance
                )
            )
        }
    }

    // The entity skips the form's checks, so the same rules are enforced before saving.
    private fun requireValidName(name: String) {
        require(name.isNotBlank()) { "Account name must not be blank" }
        require(name.length <= MAX_ACCOUNT_NAME_LENGTH) {
            "Account name too long: ${name.length} > $MAX_ACCOUNT_NAME_LENGTH"
        }
    }
}
