package com.lilianluca.ledgerly.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.data.TransactionRepository
import com.lilianluca.ledgerly.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransactionsViewModel(
    private val repository: TransactionRepository,
    accountRepository: AccountRepository
) : ViewModel() {
    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.observeAll(),
        accountRepository.observeAll(),
        accountRepository.observeNames()
    ) { transactions, accounts, accountNames ->
        TransactionsUiState(
            transactions = transactions,
            accounts = accounts,
            accountNames = accountNames
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionsUiState(isLoading = true)
        )

    // The last deleted transaction, kept while the "Undo" snackbar is shown.
    private val _recentlyDeleted = MutableStateFlow<Transaction?>(null)
    val recentlyDeleted: StateFlow<Transaction?> = _recentlyDeleted.asStateFlow()

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            val transaction = repository.getById(id) ?: return@launch
            repository.delete(id)
            _recentlyDeleted.value = transaction
        }
    }

    fun undoDelete() {
        val transaction = _recentlyDeleted.value ?: return
        _recentlyDeleted.value = null
        viewModelScope.launch { repository.restore(transaction) }
    }

    // The snackbar went away without "Undo"; the delete stays.
    fun clearRecentlyDeleted() {
        _recentlyDeleted.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                TransactionsViewModel(
                    repository = app.transactionRepository,
                    accountRepository = app.accountRepository
                )
            }
        }
    }
}
