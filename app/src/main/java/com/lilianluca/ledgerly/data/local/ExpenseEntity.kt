package com.lilianluca.ledgerly.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lilianluca.ledgerly.model.Category
import java.time.LocalDate

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val description: String,
    val category: Category,
    val date: LocalDate
)
