package com.lilianluca.ledgerly.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.data.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TransactionsViewModel(
    private val repository: TransactionRepository,
    accountRepository: AccountRepository
) : ViewModel() {
    val uiState: StateFlow<TransactionsUiState> = combine(
        repository.observeAll(),
        accountRepository.observeAll()
    ) { transactions, accounts ->
        TransactionsUiState(
            transactions = transactions,
            accountNames = accounts.associate { it.id to it.name }
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionsUiState()
        )

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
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
