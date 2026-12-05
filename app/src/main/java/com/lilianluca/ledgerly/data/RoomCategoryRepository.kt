package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.data.local.CategoryDao
import com.lilianluca.ledgerly.data.local.toModel
import com.lilianluca.ledgerly.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(private val dao: CategoryDao) : CategoryRepository {
    override fun observeActive(): Flow<List<Category>> =
        dao.observeActiveByUsage().map { entities -> entities.map { it.toModel() } }

    override fun observeAll(): Flow<List<Category>> =
        dao.observeAll().map { entities -> entities.map { it.toModel() } }
}
