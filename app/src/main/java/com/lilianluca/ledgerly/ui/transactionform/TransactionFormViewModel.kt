package com.lilianluca.ledgerly.ui.transactionform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.data.TransactionRepository
import com.lilianluca.ledgerly.data.UserPreferencesRepository
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.util.toAmountInput
import com.lilianluca.ledgerly.util.toCentsOrNull
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TransactionFormViewModel(
    // Set when the form edits an existing transaction (the EditTransaction route), null when it adds one.
    private val editingId: Long?,
    private val repository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(TransactionFormUiState(editingId = editingId))
    val uiState: StateFlow<TransactionFormUiState> = _uiState.asStateFlow()

    init {
        if (editingId == null) loadDefaults() else loadTransaction(editingId)
    }

    private fun loadDefaults() {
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

    // Fills the form with the saved transaction. The last used category and account are not
    // touched: editing an old transaction should not change what a new one starts with.
    private fun loadTransaction(id: Long) {
        viewModelScope.launch {
            val transaction = repository.getById(id)
            if (transaction == null) {
                // Already deleted (e.g. the screen was restored later); there is nothing to edit.
                _uiState.update { it.copy(isSaved = true) }
                return@launch
            }
            val accounts = accountRepository.observeAll().first()
            _uiState.update {
                it.copy(
                    type = transaction.type,
                    amount = transaction.amount.toAmountInput(),
                    description = transaction.description,
                    category = transaction.category ?: it.category,
                    accounts = accounts,
                    selectedAccountId = transaction.accountId,
                    // Only a transfer has a target; others get one ready in case the type changes.
                    selectedToAccountId = transaction.toAccountId
                        ?: accounts.firstOrNull { a -> a.id != transaction.accountId }?.id,
                    date = transaction.date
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
            val description = state.description.trim()
            val category = if (isExpense) state.category else null
            val targetId = if (isTransfer) toAccountId else null
            if (editingId != null) {
                repository.update(
                    Transaction(
                        id = editingId,
                        amount = amount,
                        description = description,
                        category = category,
                        date = state.date,
                        type = state.type,
                        accountId = accountId,
                        toAccountId = targetId
                    )
                )
            } else {
                repository.add(
                    type = state.type,
                    amount = amount,
                    description = description,
                    category = category,
                    accountId = accountId,
                    toAccountId = targetId,
                    date = state.date
                )
                if (isExpense) {
                    preferencesRepository.setLastCategory(category = state.category)
                }
                preferencesRepository.setLastAccountId(id = accountId)
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    // Only in edit mode. The screen closes the same way as after saving.
    fun delete() {
        val id = editingId ?: return
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.delete(id)
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                // Navigation puts the route's arguments into the SavedStateHandle under their
                // property names, so EditTransaction(id) is readable as "id"; AddTransaction has none.
                val editingId = createSavedStateHandle().get<Long>("id")
                TransactionFormViewModel(
                    editingId = editingId,
                    repository = app.transactionRepository,
                    accountRepository = app.accountRepository,
                    preferencesRepository = app.userPreferencesRepository
                )
            }
        }
    }
}
