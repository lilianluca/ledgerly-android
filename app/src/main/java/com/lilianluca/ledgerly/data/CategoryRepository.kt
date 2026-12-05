package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    // Active categories for the pickers, the most used first.
    fun observeActive(): Flow<List<Category>>
}
