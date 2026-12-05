package com.lilianluca.ledgerly.ui.addexpense

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.Category

data class AddExpenseUiState(
    val amount: String = "",
    val description: String = "",
    val category: Category = Category.FOOD,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    @param:StringRes val amountError: Int? = null,
    @param:StringRes val descriptionError: Int? = null,
    @param:StringRes val accountError: Int? = null,

    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
