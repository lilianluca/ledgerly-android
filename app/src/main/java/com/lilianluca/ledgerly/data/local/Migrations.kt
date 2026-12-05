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

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE accounts (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                initial_balance INTEGER NOT NULL,
                is_archived INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO accounts (id, name, type, initial_balance, is_archived)
            VALUES (1, 'Cash', 'CASH', 0, 0)
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE transactions_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                amount INTEGER NOT NULL,
                description TEXT NOT NULL,
                category TEXT NULL,
                date TEXT NOT NULL,
                type TEXT NOT NULL,
                account_id INTEGER NOT NULL,
                to_account_id INTEGER,
                FOREIGN KEY(account_id) REFERENCES accounts(id)
                    ON DELETE RESTRICT,
                FOREIGN KEY(to_account_id) REFERENCES accounts(id)
                    ON DELETE RESTRICT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO transactions_new (id, amount, description, category, date, type, account_id, to_account_id)
            SELECT id, amount, description, category, date, 'EXPENSE', 1, NULL FROM transactions
            """.trimIndent()
        )
        db.execSQL("DROP TABLE transactions")
        db.execSQL("ALTER TABLE transactions_new RENAME TO transactions")
        db.execSQL("CREATE INDEX index_transactions_account_id ON transactions (account_id)")
        db.execSQL("CREATE INDEX index_transactions_to_account_id ON transactions (to_account_id)")
    }
}

// Categories move from a fixed list in the code to their own table. The five old categories
// become the matching default rows (FOOD is now Groceries, ids from DEFAULT_CATEGORIES), and
// the text column transactions.category becomes the foreign key category_id.
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                type TEXT NOT NULL,
                name TEXT,
                default_key TEXT,
                icon TEXT NOT NULL,
                color TEXT NOT NULL,
                is_essential INTEGER NOT NULL,
                is_archived INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.insertDefaultCategories()
        // SQLite cannot change a column's type or add a foreign key to an existing table,
        // so the table is rebuilt: create the new one, copy the rows, swap them.
        db.execSQL(
            """
            CREATE TABLE transactions_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                amount INTEGER NOT NULL,
                description TEXT NOT NULL,
                category_id INTEGER,
                date TEXT NOT NULL,
                type TEXT NOT NULL,
                account_id INTEGER NOT NULL,
                to_account_id INTEGER,
                FOREIGN KEY(account_id) REFERENCES accounts(id) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(to_account_id) REFERENCES accounts(id) ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(category_id) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO transactions_new (id, amount, description, category_id, date, type, account_id, to_account_id)
            SELECT id, amount, description,
                CASE category
                    WHEN 'FOOD' THEN 1
                    WHEN 'HOUSING' THEN 3
                    WHEN 'TRANSPORT' THEN 4
                    WHEN 'ENTERTAINMENT' THEN 9
                    WHEN 'OTHER' THEN 12
                    ELSE NULL
                END,
                date, type, account_id, to_account_id
            FROM transactions
            """.trimIndent()
        )
        db.execSQL("DROP TABLE transactions")
        db.execSQL("ALTER TABLE transactions_new RENAME TO transactions")
        db.execSQL("CREATE INDEX index_transactions_account_id ON transactions (account_id)")
        db.execSQL("CREATE INDEX index_transactions_to_account_id ON transactions (to_account_id)")
        db.execSQL("CREATE INDEX index_transactions_category_id ON transactions (category_id)")
    }
}
