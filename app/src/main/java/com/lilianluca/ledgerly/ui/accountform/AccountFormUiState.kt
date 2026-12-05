package com.lilianluca.ledgerly.ui.accountform

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.model.AccountType

data class AccountFormUiState(
    val name: String = "",
    val type: AccountType = AccountType.CHECKING,
    val initialBalance: String = "",
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val initialBalanceError: Int? = null,

    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
