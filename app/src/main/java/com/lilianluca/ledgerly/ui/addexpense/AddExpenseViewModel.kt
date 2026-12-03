package com.lilianluca.ledgerly.ui.addexpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.ExpenseRepository
import com.lilianluca.ledgerly.data.UserPreferencesRepository
import com.lilianluca.ledgerly.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddExpenseViewModel(
    private val repository: ExpenseRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val category = preferencesRepository.lastCategory.first()
            if (category != null) {
                _uiState.update { it.copy(category = category) }
            }
        }
    }

    fun onAmountChange(value: String) {
        _uiState.update { it.copy(amount = value, amountError = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, descriptionError = null) }
    }

    fun onCategoryChange(value: Category) {
        _uiState.update { it.copy(category = value) }
    }

    fun save() {
        val state = _uiState.value

        if (state.isSaving || state.isSaved) return

        val amount = state.amount
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()

        val amountError = when {
            amount == null || !amount.isFinite() -> "Enter a valid number"
            amount <= 0 -> "Enter a positive number"
            else -> null
        }
        val descriptionError = if (state.description.isBlank()) "Enter description" else null

        _uiState.update { it.copy(amountError = amountError, descriptionError = descriptionError) }
        if (amount == null || amountError != null || descriptionError != null) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.add(
                amount = amount,
                description = state.description.trim(),
                category = state.category
            )
            preferencesRepository.setLastCategory(category = state.category)
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                AddExpenseViewModel(app.expenseRepository, app.userPreferencesRepository)
            }
        }
    }
}
