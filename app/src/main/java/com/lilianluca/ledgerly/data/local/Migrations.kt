package com.lilianluca.ledgerly.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                amount INTEGER NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                date TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO transactions (id, amount, description, category, date)
            SELECT id, CAST(ROUND(amount * 100) AS INTEGER), description, category, date FROM expenses
            """.trimIndent()
        )
        db.execSQL(
            """
            DROP TABLE expenses
            """.trimIndent()
        )
    }
}
