package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.CategoryDao
import com.lilianluca.ledgerly.data.local.CategoryEntity
import com.lilianluca.ledgerly.data.local.toEntity
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.model.MAX_CATEGORY_NAME_LENGTH
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(private val dao: CategoryDao) : CategoryRepository {
    override fun observeActive(): Flow<List<Category>> =
        dao.observeActiveByUsage().map { entities -> entities.map { it.toModel() } }

    override fun observeAll(): Flow<List<Category>> =
        dao.observeAll().map { entities -> entities.map { it.toModel() } }

    override suspend fun getById(id: Long): Category? = dao.getById(id)?.toModel()

    override suspend fun add(
        type: CategoryType,
        name: String,
        icon: CategoryIcon,
        color: CategoryColor,
        isEssential: Boolean
    ) {
        requireValidName(name)
        dao.insert(
            CategoryEntity(
                type = type,
                name = name,
                defaultKey = null,
                icon = icon,
                color = color,
                // Only expenses are split into essential and discretionary.
                isEssential = isEssential && type == CategoryType.EXPENSE
            )
        )
    }

    override suspend fun update(category: Category) {
        // null is allowed only for a default category, which then keeps its translated name.
        if (category.name != null || category.defaultKey == null) {
            requireValidName(category.name.orEmpty())
        }
        dao.update(
            id = category.id,
            name = category.name,
            icon = category.icon,
            color = category.color,
            isEssential = category.isEssential && category.type == CategoryType.EXPENSE,
            isArchived = category.isArchived
        )
    }

    override suspend fun countTransactions(id: Long): Int = dao.countTransactions(id)

    override suspend fun remove(id: Long): CategoryRemoval =
        if (dao.deleteOrArchive(id)) CategoryRemoval.ARCHIVED else CategoryRemoval.DELETED

    override suspend fun restore(category: Category, removal: CategoryRemoval) {
        when (removal) {
            CategoryRemoval.ARCHIVED -> dao.setArchived(category.id, archived = false)
            CategoryRemoval.DELETED -> dao.insert(category.toEntity())
        }
    }

    // The entity skips the form's checks, so the same rules are enforced before saving.
    private fun requireValidName(name: String) {
        require(name.isNotBlank()) { "Category name must not be blank" }
        require(name.length <= MAX_CATEGORY_NAME_LENGTH) {
            "Category name too long: ${name.length} > $MAX_CATEGORY_NAME_LENGTH"
        }
    }
}
