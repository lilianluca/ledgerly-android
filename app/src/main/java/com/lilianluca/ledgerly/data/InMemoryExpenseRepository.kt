package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Expense
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

class InMemoryExpenseRepository : ExpenseRepository {
    private val expenses = MutableStateFlow<List<Expense>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<Expense>> = expenses.asStateFlow()

    override suspend fun add(
        amount: Double,
        description: String,
        category: Category,
        date: LocalDate
    ): Expense {
        val expense = Expense(
            id = nextId++,
            amount = amount,
            description = description,
            category = category,
            date = date
        )
        expenses.update { currentList -> currentList + expense }
        return expense
    }

    override suspend fun delete(id: Long): Boolean {
        val before = expenses.getAndUpdate { list -> list.filterNot { it.id == id } }
        return before.any { it.id == id }
    }
}
