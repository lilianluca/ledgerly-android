package com.lilianluca.ledgerly.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category

// The name to show: the user's own for a category they created, the translated one for a default.
@Composable
fun Category.label(): String = name ?: defaultCategoryLabel(defaultKey)

// The translated name of a default category (by its key from DefaultCategories.kt).
@Composable
fun defaultCategoryLabel(defaultKey: String?): String {
    val res = defaultKey?.let { DEFAULT_CATEGORY_LABELS[it] } ?: R.string.category_other
    return stringResource(res)
}

// Keys from DefaultCategories.kt (stored in the database) to their names in strings.xml.
private val DEFAULT_CATEGORY_LABELS = mapOf(
    "GROCERIES" to R.string.category_groceries,
    "RESTAURANTS" to R.string.category_restaurants,
    "HOUSING" to R.string.category_housing,
    "TRANSPORT" to R.string.category_transport,
    "HOUSEHOLD" to R.string.category_household,
    "HEALTH" to R.string.category_health,
    "SUBSCRIPTIONS" to R.string.category_subscriptions,
    "EDUCATION" to R.string.category_education,
    "ENTERTAINMENT" to R.string.category_entertainment,
    "GIFTS" to R.string.category_gifts,
    "PETS" to R.string.category_pets,
    "OTHER" to R.string.category_other,
    "WORK" to R.string.category_work,
    "FAMILY" to R.string.category_family,
    "SCHOLARSHIP" to R.string.category_scholarship,
    "INTEREST" to R.string.category_interest,
    "CASHBACK" to R.string.category_cashback,
    "OTHER_INCOME" to R.string.category_other_income
)
