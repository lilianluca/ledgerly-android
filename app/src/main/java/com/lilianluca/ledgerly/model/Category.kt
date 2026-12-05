package com.lilianluca.ledgerly.model

const val MAX_CATEGORY_NAME_LENGTH = 30

// A category of expenses or income, stored in the database so the user can add their own.
data class Category(
    val id: Long,
    val type: CategoryType,
    // Set for a category the user created; null for a default one, which has a defaultKey and
    // is shown under a translated name instead.
    val name: String?,
    val defaultKey: String?,
    val icon: CategoryIcon,
    val color: CategoryColor,
    val isEssential: Boolean,
    val isArchived: Boolean = false
)
