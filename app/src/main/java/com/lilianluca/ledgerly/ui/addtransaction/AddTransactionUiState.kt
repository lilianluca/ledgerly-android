package com.lilianluca.ledgerly.ui.addtransaction

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate

data class AddTransactionUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val description: String = "",
    val category: Category = Category.FOOD,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val selectedToAccountId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    @param:StringRes val amountError: Int? = null,
    @param:StringRes val descriptionError: Int? = null,
    @param:StringRes val accountError: Int? = null,
    @param:StringRes val toAccountError: Int? = null,

    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
