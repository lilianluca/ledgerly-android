package com.lilianluca.ledgerly.data

import com.lilianluca.ledgerly.model.Category
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val lastCategory: Flow<Category?>

    suspend fun setLastCategory(category: Category)

    val lastAccountId: Flow<Long?>

    suspend fun setLastAccountId(id: Long)

    // Statistics: show changes against the previous month in crowns (true) or percent (false).
    val changesInCrowns: Flow<Boolean>

    suspend fun setChangesInCrowns(value: Boolean)
}
