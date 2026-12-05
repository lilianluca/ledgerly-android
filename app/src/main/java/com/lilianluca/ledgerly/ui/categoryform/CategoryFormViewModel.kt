package com.lilianluca.ledgerly.ui.categoryform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.data.CategoryRepository
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.model.MAX_CATEGORY_NAME_LENGTH
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryFormViewModel(
    // Set when the form edits a category (the EditCategory route), null when it adds one.
    private val editingId: Long?,
    // The type of a new category; ignored when editing (the saved type is used).
    newType: CategoryType,
    private val repository: CategoryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        CategoryFormUiState(editingId = editingId, type = newType, isLoading = editingId != null)
    )
    val uiState: StateFlow<CategoryFormUiState> = _uiState.asStateFlow()

    init {
        if (editingId != null) loadCategory(editingId)
    }

    private fun loadCategory(id: Long) {
        viewModelScope.launch {
            val category = repository.getById(id)
            if (category == null) {
                // Deleted in the meantime; there is nothing to edit.
                _uiState.update { it.copy(isSaved = true) }
                return@launch
            }
            val count = repository.countTransactions(id)
            val activeOfType = repository.observeActive().first().count { it.type == category.type }
            _uiState.update {
                it.copy(
                    type = category.type,
                    defaultKey = category.defaultKey,
                    name = category.name,
                    icon = category.icon,
                    color = category.color,
                    isEssential = category.isEssential,
                    isArchived = category.isArchived,
                    transactionCount = count,
                    canRemove = category.isArchived || activeOfType > 1,
                    isLoading = false
                )
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onIconChange(value: CategoryIcon) {
        _uiState.update { it.copy(icon = value) }
    }

    fun onColorChange(value: CategoryColor) {
        _uiState.update { it.copy(color = value) }
    }

    fun onEssentialChange(value: Boolean) {
        _uiState.update { it.copy(isEssential = value) }
    }

    // Takes effect on Save, like every other change in the form.
    fun onRestore() {
        _uiState.update { it.copy(isArchived = false) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        // An untouched default keeps null (its translated name); anything typed is trimmed.
        val name = state.name?.trim()
        val nameError = when {
            name == null -> null
            name.isEmpty() -> R.string.error_name_empty
            name.length > MAX_CATEGORY_NAME_LENGTH -> R.string.error_name_too_long
            else -> null
        }
        if (nameError != null) {
            _uiState.update { it.copy(nameError = nameError) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            if (editingId != null) {
                repository.update(
                    Category(
                        id = editingId,
                        type = state.type,
                        name = name,
                        defaultKey = state.defaultKey,
                        icon = state.icon,
                        color = state.color,
                        isEssential = state.isEssential,
                        isArchived = state.isArchived
                    )
                )
            } else {
                repository.add(
                    type = state.type,
                    // A new category always has a typed name, so name is not null here.
                    name = name.orEmpty(),
                    icon = state.icon,
                    color = state.color,
                    isEssential = state.isEssential
                )
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                // EditCategory(id) puts "id" into the SavedStateHandle, AddCategory(isIncome)
                // puts "isIncome"; each route has only its own.
                val handle = createSavedStateHandle()
                val isIncome = handle.get<Boolean>("isIncome") ?: false
                CategoryFormViewModel(
                    editingId = handle.get<Long>("id"),
                    newType = if (isIncome) CategoryType.INCOME else CategoryType.EXPENSE,
                    repository = app.categoryRepository
                )
            }
        }
    }
}
