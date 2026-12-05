package com.lilianluca.ledgerly.ui.accountform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.MAX_ACCOUNT_NAME_LENGTH
import com.lilianluca.ledgerly.util.toAmountInput
import com.lilianluca.ledgerly.util.toCentsOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AccountFormViewModel(
    // Set when the form edits an existing account (the EditAccount route), null when it adds one.
    private val editingId: Long?,
    private val repository: AccountRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        // A new account starts empty; only an edited one has something to load.
        AccountFormUiState(editingId = editingId, isLoading = editingId != null)
    )
    val uiState: StateFlow<AccountFormUiState> = _uiState.asStateFlow()

    init {
        if (editingId != null) loadAccount(editingId)
    }

    private fun loadAccount(id: Long) {
        viewModelScope.launch {
            val account = repository.getById(id)
            if (account == null) {
                // Deleted or archived in the meantime; there is nothing to edit.
                _uiState.update { it.copy(isSaved = true) }
                return@launch
            }
            _uiState.update {
                it.copy(
                    name = account.name,
                    type = account.type,
                    // The field is optional, so a zero start stays empty like in a new account.
                    initialBalance = if (account.initialBalance == 0L) {
                        ""
                    } else {
                        account.initialBalance.toAmountInput()
                    },
                    transactionsTotal = account.balance - account.initialBalance,
                    isLoading = false
                )
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null) }
    }

    fun onAccountTypeChange(value: AccountType) {
        _uiState.update { it.copy(type = value) }
    }

    fun onInitialBalanceChange(value: String) {
        _uiState.update { it.copy(initialBalance = value, initialBalanceError = null) }
    }

    fun onToggleInitialBalanceSign() {
        _uiState.update { state ->
            val initialBalance = state.initialBalance
            val toggled =
                if (initialBalance.startsWith("-")) {
                    initialBalance.removePrefix("-")
                } else {
                    "-$initialBalance"
                }
            state.copy(initialBalance = toggled, initialBalanceError = null)
        }
    }

    fun save() {
        val state = _uiState.value
        val name = state.name.trim()

        if (state.isSaving || state.isSaved) return

        val nameError = when {
            name.isEmpty() -> R.string.error_name_empty
            name.length > MAX_ACCOUNT_NAME_LENGTH -> R.string.error_name_too_long
            else -> null
        }

        val initialBalance =
            if (state.initialBalance.isBlank()) 0L else state.initialBalance.toCentsOrNull()

        val initialBalanceError =
            if (initialBalance == null) R.string.error_amount_invalid else null

        _uiState.update {
            it.copy(
                nameError = nameError,
                initialBalanceError = initialBalanceError
            )
        }
        if (initialBalance == null || nameError != null) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            if (editingId != null) {
                repository.update(
                    id = editingId,
                    name = name,
                    type = state.type,
                    initialBalance = initialBalance
                )
            } else {
                repository.add(
                    name = name,
                    type = state.type,
                    initialBalance = initialBalance
                )
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                // As in TransactionFormViewModel: the EditAccount route's id is in the handle.
                AccountFormViewModel(
                    editingId = createSavedStateHandle().get<Long>("id"),
                    repository = app.accountRepository
                )
            }
        }
    }
}
