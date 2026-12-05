package com.lilianluca.ledgerly

import android.app.Application
import androidx.room.Room
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.data.CategoryRepository
import com.lilianluca.ledgerly.data.DataStoreUserPreferencesRepository
import com.lilianluca.ledgerly.data.RoomAccountRepository
import com.lilianluca.ledgerly.data.RoomCategoryRepository
import com.lilianluca.ledgerly.data.RoomTransactionRepository
import com.lilianluca.ledgerly.data.TransactionRepository
import com.lilianluca.ledgerly.data.UserPreferencesRepository
import com.lilianluca.ledgerly.data.local.LedgerlyDatabase
import com.lilianluca.ledgerly.data.local.MIGRATION_1_2
import com.lilianluca.ledgerly.data.local.MIGRATION_2_3
import com.lilianluca.ledgerly.data.local.MIGRATION_3_4
import com.lilianluca.ledgerly.data.local.SEED_DEFAULT_DATA

class LedgerlyApplication : Application() {
    private val database: LedgerlyDatabase by lazy {
        Room.databaseBuilder(
            context = this,
            klass = LedgerlyDatabase::class.java,
            name = "ledgerly.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .addCallback(SEED_DEFAULT_DATA)
            .build()
    }

    val transactionRepository: TransactionRepository by lazy {
        RoomTransactionRepository(database.transactionDao(), database.categoryDao())
    }

    val categoryRepository: CategoryRepository by lazy {
        RoomCategoryRepository(database.categoryDao())
    }

    val accountRepository: AccountRepository by lazy {
        RoomAccountRepository(database.accountDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        DataStoreUserPreferencesRepository(this)
    }
}
