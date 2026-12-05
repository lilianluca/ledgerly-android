package com.lilianluca.ledgerly.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lilianluca.ledgerly.model.CategoryType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreUserPreferencesRepository(private val context: Context) : UserPreferencesRepository {
    override val lastExpenseCategoryId: Flow<Long?> =
        context.dataStore.data.map { preferences -> preferences[LAST_EXPENSE_CATEGORY_ID] }

    override val lastIncomeCategoryId: Flow<Long?> =
        context.dataStore.data.map { preferences -> preferences[LAST_INCOME_CATEGORY_ID] }

    override suspend fun setLastCategoryId(type: CategoryType, id: Long) {
        context.dataStore.edit { preferences ->
            val key = when (type) {
                CategoryType.EXPENSE -> LAST_EXPENSE_CATEGORY_ID
                CategoryType.INCOME -> LAST_INCOME_CATEGORY_ID
            }
            preferences[key] = id
        }
    }

    override val lastAccountId: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[LAST_ACCOUNT_ID]
    }

    override suspend fun setLastAccountId(id: Long) {
        context.dataStore.edit { preferences ->
            preferences[LAST_ACCOUNT_ID] = id
        }
    }

    // Percent until the user picks crowns.
    override val changesInCrowns: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[CHANGES_IN_CROWNS] ?: false
    }

    override suspend fun setChangesInCrowns(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CHANGES_IN_CROWNS] = value
        }
    }

    private companion object {
        // The old "last_category" (a name of the former enum) is simply no longer read.
        val LAST_EXPENSE_CATEGORY_ID = longPreferencesKey("last_expense_category_id")
        val LAST_INCOME_CATEGORY_ID = longPreferencesKey("last_income_category_id")
        val LAST_ACCOUNT_ID = longPreferencesKey("last_account_id")
        val CHANGES_IN_CROWNS = booleanPreferencesKey("changes_in_crowns")
    }
}
