package com.lilianluca.ledgerly.ui.accounts

import com.lilianluca.ledgerly.model.Account

data class AccountsUiState(val accounts: List<Account> = emptyList()) {
    val totalBalance: Long = accounts.sumOf { it.balance }
}
