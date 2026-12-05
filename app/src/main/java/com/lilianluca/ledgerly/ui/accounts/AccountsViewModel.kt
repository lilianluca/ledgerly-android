package com.lilianluca.ledgerly.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lilianluca.ledgerly.LedgerlyApplication
import com.lilianluca.ledgerly.data.AccountRemoval
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.model.Account
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountsViewModel(private val repository: AccountRepository) : ViewModel() {
    val uiState: StateFlow<AccountsUiState> = repository.observeAll()
        .map { accounts -> AccountsUiState(accounts = accounts) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AccountsUiState(isLoading = true)
        )

    // The last removed account and how it was removed, kept while the "Undo" snackbar is shown.
    private val _recentlyRemoved = MutableStateFlow<RemovedAccount?>(null)
    val recentlyRemoved: StateFlow<RemovedAccount?> = _recentlyRemoved.asStateFlow()

    fun removeAccount(id: Long) {
        viewModelScope.launch {
            val account = repository.getById(id) ?: return@launch
            val removal = repository.remove(id)
            _recentlyRemoved.value = RemovedAccount(account, removal)
        }
    }

    fun undoRemove() {
        val removed = _recentlyRemoved.value ?: return
        _recentlyRemoved.value = null
        viewModelScope.launch { repository.restore(removed.account, removed.removal) }
    }

    fun clearRecentlyRemoved() {
        _recentlyRemoved.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as LedgerlyApplication
                AccountsViewModel(app.accountRepository)
            }
        }
    }
}

data class RemovedAccount(val account: Account, val removal: AccountRemoval)
