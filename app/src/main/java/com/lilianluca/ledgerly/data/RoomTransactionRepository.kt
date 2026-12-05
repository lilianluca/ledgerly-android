package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.TransactionDao
import com.lilianluca.ledgerly.data.local.TransactionEntity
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
        date: LocalDate
    ) {
        require(type != TransactionType.TRANSFER) { "Transfers are not supported yet" }

        val entity = TransactionEntity(
            amount = amount,
            description = description,
            category = category,
            date = date,
            type = type,
            accountId = accountId
        )
        dao.insert(entity)
    }

    override suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0
}
