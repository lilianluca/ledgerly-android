package com.lilianluca.ledgerly.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lilianluca.ledgerly.model.Category
import java.time.LocalDate

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val description: String,
    val category: Category,
    val date: LocalDate
)
