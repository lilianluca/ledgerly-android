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

    suspend fun getById(id: Long): Transaction?

    // The Transaction model checks its own rules (positive amount, transfer accounts...)
    // when it is created, so an invalid transaction cannot even reach this call.
    suspend fun update(transaction: Transaction)

    suspend fun delete(id: Long): Boolean

    // Puts a deleted transaction back with its original id (undo after delete).
    suspend fun restore(transaction: Transaction)
}
