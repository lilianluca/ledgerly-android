package com.lilianluca.ledgerly.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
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

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    // Only what the form edits; the type stays as it was created, so transactions never
    // end up with a category of the other type.
    @Query(
        """
        UPDATE categories
        SET name = :name, icon = :icon, color = :color, is_essential = :isEssential,
            is_archived = :isArchived
        WHERE id = :id
        """
    )
    suspend fun update(
        id: Long,
        name: String?,
        icon: CategoryIcon,
        color: CategoryColor,
        isEssential: Boolean,
        isArchived: Boolean
    ): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE category_id = :id")
    suspend fun countTransactions(id: Long): Int

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("UPDATE categories SET is_archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean): Int

    // The same rule as for accounts: a used category cannot be deleted (the foreign key
    // forbids it, and its transactions would lose their category), so it is archived.
    // Returns true when the category was archived, false when it was deleted.
    @Transaction
    suspend fun deleteOrArchive(id: Long): Boolean {
        val isUsed = countTransactions(id) > 0
        if (isUsed) setArchived(id, archived = true) else deleteById(id)
        return isUsed
    }
}
