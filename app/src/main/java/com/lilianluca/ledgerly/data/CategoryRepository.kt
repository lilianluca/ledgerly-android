package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import kotlinx.coroutines.flow.Flow

enum class CategoryRemoval { DELETED, ARCHIVED }

interface CategoryRepository {
    // Active categories for the pickers, the most used first.
    fun observeActive(): Flow<List<Category>>

    // Every category, archived ones included, in the default order; for the management screen.
    fun observeAll(): Flow<List<Category>>

    suspend fun getById(id: Long): Category?

    suspend fun add(
        type: CategoryType,
        name: String,
        icon: CategoryIcon,
        color: CategoryColor,
        isEssential: Boolean
    )

    // Saves the name, icon, color, essential flag and archived flag; the type cannot change.
    suspend fun update(category: Category)

    suspend fun countTransactions(id: Long): Int

    // Deletes an unused category, archives a used one.
    suspend fun remove(id: Long): CategoryRemoval

    // Undoes remove(): unarchives, or inserts the deleted category again with the same id.
    suspend fun restore(category: Category, removal: CategoryRemoval)
}
