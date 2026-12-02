package com.lilianluca.ledgerly.ui.addexpense

import android.util.Log
import androidx.lifecycle.ViewModel
import com.lilianluca.ledgerly.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AddExpenseViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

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
        if (amountError != null || descriptionError != null) return

        Log.d("Expense", "Valid $amount")
    }
}
