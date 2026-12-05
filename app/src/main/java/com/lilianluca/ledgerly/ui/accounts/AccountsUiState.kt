package com.lilianluca.ledgerly.ui.accounts

import com.lilianluca.ledgerly.model.Account

data class AccountsUiState(
    val accounts: List<Account> = emptyList(),
    // True only for the initial value, until the database answers for the first time;
    // until then an empty list would wrongly read as "you have nothing yet".
    val isLoading: Boolean = false
) {
    val totalBalance: Long = accounts.sumOf { it.balance }
}
