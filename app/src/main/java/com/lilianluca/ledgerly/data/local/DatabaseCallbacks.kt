package com.lilianluca.ledgerly.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

const val DEFAULT_ACCOUNT_ID = 1L

// A brand-new database (not a migrated one) starts with a cash account and the default categories.
val SEED_DEFAULT_DATA = object : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            INSERT INTO accounts (id, name, type, initial_balance, is_archived)
            VALUES ($DEFAULT_ACCOUNT_ID, 'Cash', 'CASH', 0, 0)
            """.trimIndent()
        )
        db.insertDefaultCategories()
    }
}
