package com.lilianluca.ledgerly.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [TransactionEntity::class, AccountEntity::class, CategoryEntity::class],
    version = 4
)
@TypeConverters(Converters::class)
abstract class LedgerlyDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
}
