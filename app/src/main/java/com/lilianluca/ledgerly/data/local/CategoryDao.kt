package com.lilianluca.ledgerly.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    // Archived ones too: old transactions still show their category. In the default order
    // (id), so the management list does not reshuffle as transactions are added.
    @Query("SELECT * FROM categories ORDER BY id")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories")
    suspend fun getAll(): List<CategoryEntity>

    // What the pickers offer: active categories, the most used first, so the usual ones are
    // at hand without scrolling. Categories used equally keep their default order (id).
    @Query(
        """
        SELECT categories.* FROM categories
        LEFT JOIN transactions ON transactions.category_id = categories.id
        WHERE categories.is_archived = 0
        GROUP BY categories.id
        ORDER BY COUNT(transactions.id) DESC, categories.id
        """
    )
    fun observeActiveByUsage(): Flow<List<CategoryEntity>>
}
