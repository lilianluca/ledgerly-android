package com.lilianluca.ledgerly.ui.accountform

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.model.AccountType

data class AccountFormUiState(
    // Null for a new account; the id of the account being edited otherwise.
    val editingId: Long? = null,
    val name: String = "",
    val type: AccountType = AccountType.CHECKING,
    val initialBalance: String = "",
    // Sum of the account's transactions (current balance minus initial balance). Lets the
    // preview card show the new current balance while the initial balance is being changed.
    val transactionsTotal: Long = 0,
    @param:StringRes val nameError: Int? = null,
    @param:StringRes val initialBalanceError: Int? = null,

    // True until the saved values are loaded, so the fields do not show defaults first
    // and then jump to the real values (or get typed into and overwritten).
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val isEditing: Boolean get() = editingId != null
}
