package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    // The category of the last new expense and of the last new income (ids), offered first
    // in the next new transaction of that type.
    val lastExpenseCategoryId: Flow<Long?>

    val lastIncomeCategoryId: Flow<Long?>

    suspend fun setLastCategoryId(type: CategoryType, id: Long)

    val lastAccountId: Flow<Long?>

    suspend fun setLastAccountId(id: Long)

    // Statistics: show changes against the previous month in crowns (true) or percent (false).
    val changesInCrowns: Flow<Boolean>

    suspend fun setChangesInCrowns(value: Boolean)
}
