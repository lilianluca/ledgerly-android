package com.lilianluca.ledgerly.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

const val DEFAULT_ACCOUNT_ID = 1L

val CREATE_DEFAULT_ACCOUNT = object : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            INSERT INTO accounts (id, name, type, initial_balance, is_archived)
            VALUES ($DEFAULT_ACCOUNT_ID, 'Cash', 'CASH', 0, 0)
            """.trimIndent()
        )
    }
}
