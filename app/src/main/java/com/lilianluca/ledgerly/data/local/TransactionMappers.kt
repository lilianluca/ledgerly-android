package com.lilianluca.ledgerly.data.local

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction

fun TransactionEntity.toModel(): Transaction = Transaction(
    id = id,
    amount = amount,
    description = description,
    category = categoryId?.let(::legacyCategoryOf),
    date = date,
    type = type,
    accountId = accountId,
    toAccountId = toAccountId
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    description = description,
    categoryId = category?.let(::legacyCategoryId),
    date = date,
    type = type,
    accountId = accountId,
    toAccountId = toAccountId
)

// Temporary bridge while the screens still use the old five-value Category enum: each value
// is stored as the id of its default category row. The screens can only pick these five,
// so no other id reaches a transaction yet. Goes away when the screens load categories
// from the database.
private val LEGACY_CATEGORY_IDS = mapOf(
    Category.FOOD to 1L,
    Category.HOUSING to 3L,
    Category.TRANSPORT to 4L,
    Category.ENTERTAINMENT to 9L,
    Category.OTHER to 12L
)

fun legacyCategoryId(category: Category): Long = LEGACY_CATEGORY_IDS.getValue(category)

private fun legacyCategoryOf(id: Long): Category =
    LEGACY_CATEGORY_IDS.entries.firstOrNull { it.value == id }?.key ?: Category.OTHER
