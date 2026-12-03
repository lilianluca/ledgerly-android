package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.ExpenseDao
import com.lilianluca.ledgerly.data.local.TransactionEntity
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Expense
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomExpenseRepository(private val dao: ExpenseDao) : ExpenseRepository {
    override fun observeAll(): Flow<List<Expense>> = dao.observeAll().map { entities ->
        entities.map { it.toModel() }
    }

    override suspend fun add(
        amount: Long,
        description: String,
        category: Category,
        date: LocalDate
    ): Expense {
        val entity = TransactionEntity(
            amount = amount,
            description = description,
            category = category,
            date = date
        )
        val newId = dao.insert(entity)
        return entity.copy(id = newId).toModel()
    }

    override suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0
}
