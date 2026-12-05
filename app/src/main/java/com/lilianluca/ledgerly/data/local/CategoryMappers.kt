package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Category

fun CategoryEntity.toModel(): Category = Category(
    id = id,
    type = type,
    name = name,
    defaultKey = defaultKey,
    icon = icon,
    color = color,
    isEssential = isEssential,
    isArchived = isArchived
)
