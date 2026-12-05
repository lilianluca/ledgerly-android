package com.lilianluca.ledgerly.ui.categories

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryType

data class CategoriesUiState(
    // The tab: expense or income categories.
    val selectedType: CategoryType = CategoryType.EXPENSE,
    // All categories of both types, archived included, in the default order.
    val categories: List<Category> = emptyList(),
    // The archived ones are folded away until the user opens them.
    val showArchived: Boolean = false,
    val isLoading: Boolean = false
) {
    val active: List<Category>
        get() = categories.filter { it.type == selectedType && !it.isArchived }

    val archived: List<Category>
        get() = categories.filter { it.type == selectedType && it.isArchived }
}
