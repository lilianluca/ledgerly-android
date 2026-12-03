package com.lilianluca.ledgerly

import android.app.Application
import androidx.room.Room
import com.lilianluca.ledgerly.data.DataStoreUserPreferencesRepository
import com.lilianluca.ledgerly.data.ExpenseRepository
import com.lilianluca.ledgerly.data.RoomExpenseRepository
import com.lilianluca.ledgerly.data.UserPreferencesRepository
import com.lilianluca.ledgerly.data.local.LedgerlyDatabase

class LedgerlyApplication : Application() {
    private val database: LedgerlyDatabase by lazy {
        Room.databaseBuilder(
            context = this,
            klass = LedgerlyDatabase::class.java,
            name = "ledgerly.db"
        ).build()
    }

    val expenseRepository: ExpenseRepository by lazy {
        RoomExpenseRepository(database.expenseDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        DataStoreUserPreferencesRepository(this)
    }
}
