package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeAll(): Flow<List<Transaction>>

    suspend fun add(
        type: TransactionType,
        amount: Long,
        description: String,
        category: Category?,
        accountId: Long,
        toAccountId: Long? = null,
        date: LocalDate = LocalDate.now()
    )

    suspend fun delete(id: Long): Boolean
}
