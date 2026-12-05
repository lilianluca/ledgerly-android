package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.TransactionDao
import com.lilianluca.ledgerly.data.local.TransactionEntity
import com.lilianluca.ledgerly.data.local.legacyCategoryId
import com.lilianluca.ledgerly.data.local.toEntity
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTransactionRepository(private val dao: TransactionDao) : TransactionRepository {
    override fun observeAll(): Flow<List<Transaction>> = dao.observeAll().map { entities ->
        entities.map { it.toModel() }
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
            categoryId = category?.let(::legacyCategoryId),
            date = date,
            type = type,
            accountId = accountId,
            toAccountId = toAccountId
        )
        dao.insert(entity)
    }

    override suspend fun getById(id: Long): Transaction? = dao.getById(id)?.toModel()

    override suspend fun update(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    override suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0

    // Insert with a non-zero id keeps that id, so the row comes back exactly as it was.
    override suspend fun restore(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }
}
