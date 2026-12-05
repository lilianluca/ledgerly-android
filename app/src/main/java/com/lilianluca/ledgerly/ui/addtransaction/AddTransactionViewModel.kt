package com.lilianluca.ledgerly.ui.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.data.TransactionRepository
import com.lilianluca.ledgerly.data.UserPreferencesRepository
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.util.toCentsOrNull
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddTransactionViewModel(
    private val repository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val category = preferencesRepository.lastCategory.first()
            if (category != null) {
                _uiState.update { it.copy(category = category) }
            }

            val accounts = accountRepository.observeAll().first()
            val lastAccountId = preferencesRepository.lastAccountId.first()
            val selectedAccount = accounts.find { it.id == lastAccountId } ?: accounts.firstOrNull()
            val toAccount = accounts.firstOrNull { it.id != selectedAccount?.id }
            _uiState.update {
                it.copy(
                    accounts = accounts,
                    selectedAccountId = selectedAccount?.id,
                    selectedToAccountId = toAccount?.id
                )
            }
        }
    }

    fun onTypeChange(value: TransactionType) {
        _uiState.update { it.copy(type = value) }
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

    // A transaction cannot happen in the future; the date picker does not offer future days,
    // and this keeps the rule even if some other caller passes one.
    fun onDateChange(value: LocalDate) {
        _uiState.update { it.copy(date = value.coerceAtMost(LocalDate.now())) }
    }

    // Picking the account that is already on the other side swaps them, so a transfer
    // can never end up with the same account on both sides.
    fun onAccountChange(id: Long) {
        _uiState.update { state ->
            val oldFrom = state.selectedAccountId
            val oldTo = state.selectedToAccountId
            state.copy(
                selectedAccountId = id,
                selectedToAccountId = if (id == oldTo) oldFrom else oldTo,
                accountError = null,
                toAccountError = null
            )
        }
    }

    fun onToAccountChange(id: Long) {
        _uiState.update { state ->
            val oldFrom = state.selectedAccountId
            val oldTo = state.selectedToAccountId
            state.copy(
                selectedAccountId = if (id == oldFrom) oldTo else oldFrom,
                selectedToAccountId = id,
                accountError = null,
                toAccountError = null
            )
        }
    }

    fun save() {
        val state = _uiState.value

        if (state.isSaving || state.isSaved) return

        val amount = state.amount.toCentsOrNull()

        val amountError = when {
            amount == null -> R.string.error_amount_invalid
            amount <= 0 -> R.string.error_amount_not_positive
            else -> null
        }
        val descriptionError =
            if (state.description.isBlank()) R.string.error_description_empty else null
        val accountId = state.selectedAccountId
        val accountError = if (accountId == null) R.string.error_account_required else null
        val isTransfer = state.type == TransactionType.TRANSFER
        val toAccountId = state.selectedToAccountId
        val toAccountError = when {
            !isTransfer -> null
            toAccountId == null -> R.string.error_account_required
            toAccountId == accountId -> R.string.error_transfer_same_account
            else -> null
        }

        _uiState.update {
            it.copy(
                amountError = amountError,
                descriptionError = descriptionError,
                accountError = accountError,
                toAccountError = toAccountError
            )
        }
        if (amount == null || accountId == null) return
        if (amountError != null || descriptionError != null || toAccountError != null) return

        val isExpense = state.type == TransactionType.EXPENSE

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.add(
                type = state.type,
                amount = amount,
                description = state.description.trim(),
                category = if (isExpense) state.category else null,
                accountId = accountId,
                toAccountId = if (isTransfer) toAccountId else null,
                date = state.date
            )
            if (isExpense) {
                preferencesRepository.setLastCategory(category = state.category)
            }
            preferencesRepository.setLastAccountId(id = accountId)
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                AddTransactionViewModel(
                    repository = app.transactionRepository,
                    accountRepository = app.accountRepository,
                    preferencesRepository = app.userPreferencesRepository
                )
            }
        }
    }
}
