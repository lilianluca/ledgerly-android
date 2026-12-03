package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Expense
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeAll(): Flow<List<Expense>>

    suspend fun add(
        amount: Double,
        description: String,
        category: Category,
        date: LocalDate = LocalDate.now()
    ): Expense

    suspend fun delete(id: Long): Boolean
}
