package com.lilianluca.ledgerly.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.CategoryRepository
import com.lilianluca.ledgerly.model.CategoryType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class CategoriesViewModel(repository: CategoryRepository) : ViewModel() {
    private val selectedType = MutableStateFlow(CategoryType.EXPENSE)
    private val showArchived = MutableStateFlow(false)

    // The data from the database and the two choices on the screen, put together.
    val uiState: StateFlow<CategoriesUiState> =
        combine(repository.observeAll(), selectedType, showArchived) { categories, type, archived ->
            CategoriesUiState(selectedType = type, categories = categories, showArchived = archived)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoriesUiState(isLoading = true)
        )

    fun onTypeChange(type: CategoryType) {
        selectedType.value = type
    }

    fun onShowArchivedChange(show: Boolean) {
        showArchived.value = show
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                CategoriesViewModel(app.categoryRepository)
            }
        }
    }
}
