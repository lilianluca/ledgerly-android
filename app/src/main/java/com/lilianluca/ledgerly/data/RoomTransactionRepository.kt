package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.CategoryDao
import com.lilianluca.ledgerly.data.local.TransactionDao
import com.lilianluca.ledgerly.data.local.TransactionEntity
import com.lilianluca.ledgerly.data.local.toEntity
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class RoomTransactionRepository(
    private val dao: TransactionDao,
    private val categoryDao: CategoryDao
) : TransactionRepository {
    // Transactions joined with their categories in Kotlin: both tables are small, and a change
    // to a category (renamed, new color) updates every transaction that shows it.
    override fun observeAll(): Flow<List<Transaction>> =
        combine(dao.observeAll(), categoryDao.observeAll()) { entities, categories ->
            val byId = categories.associate { it.id to it.toModel() }
            entities.map { it.toModel(byId) }
        }

    override suspend fun add(
        type: TransactionType,
        amount: Long,
        description: String,
        category: Category?,
        accountId: Long,
        toAccountId: Long?,
        date: LocalDate
    ) {
        // The entity skips the model's checks, so the same rules are enforced here before saving.
        require((type == TransactionType.TRANSFER) == (toAccountId != null)) {
            "Only a transfer has a target account, and every transfer needs one"
        }
        require(toAccountId != accountId) { "Transfer must go to a different account" }

        val entity = TransactionEntity(
            amount = amount,
            description = description,
            categoryId = category?.id,
            date = date,
            type = type,
            accountId = accountId,
            toAccountId = toAccountId
        )
        dao.insert(entity)
    }

    override suspend fun getById(id: Long): Transaction? {
        val entity = dao.getById(id) ?: return null
        return entity.toModel(categoryDao.getAll().associate { it.id to it.toModel() })
    }

    override suspend fun update(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    override suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0

    // Insert with a non-zero id keeps that id, so the row comes back exactly as it was.
    override suspend fun restore(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }
}
