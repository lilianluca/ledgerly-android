package com.lilianluca.ledgerly.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lilianluca.ledgerly.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreUserPreferencesRepository(private val context: Context) : UserPreferencesRepository {
    override val lastCategory: Flow<Category?> = context.dataStore.data.map { preferences ->
        val name = preferences[LAST_CATEGORY]
        Category.entries.find { it.name == name }
    }

    override suspend fun setLastCategory(category: Category) {
        context.dataStore.edit { preferences ->
            preferences[LAST_CATEGORY] = category.name
        }
    }

    private companion object {
        val LAST_CATEGORY = stringPreferencesKey("last_category")
    }
}
