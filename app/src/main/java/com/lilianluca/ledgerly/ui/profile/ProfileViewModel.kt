package com.lilianluca.ledgerly.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.CategoryRepository
import com.lilianluca.ledgerly.model.CategoryType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    // Active categories of each type, for the summary under "Categories".
    val expenseCategoryCount: Int = 0,
    val incomeCategoryCount: Int = 0,
    val isLoading: Boolean = false
)

class ProfileViewModel(categoryRepository: CategoryRepository) : ViewModel() {
    val uiState: StateFlow<ProfileUiState> = categoryRepository.observeAll()
        .map { categories ->
            val active = categories.filterNot { it.isArchived }
            ProfileUiState(
                expenseCategoryCount = active.count { it.type == CategoryType.EXPENSE },
                incomeCategoryCount = active.count { it.type == CategoryType.INCOME }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState(isLoading = true)
        )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                ProfileViewModel(app.categoryRepository)
            }
        }
    }
}
