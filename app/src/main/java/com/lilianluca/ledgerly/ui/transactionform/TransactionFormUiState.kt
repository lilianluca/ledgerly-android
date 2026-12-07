package com.lilianluca.ledgerly.ui.transactionform

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate

data class TransactionFormUiState(
    // Null for a new transaction; the id of the transaction being edited otherwise.
    val editingId: Long? = null,
    // Only EXPENSE, INCOME, TRANSFER or INVESTMENT (the four chips); a refund is an expense with
    // isRefund on, and is saved as REFUND (see savedType).
    val type: TransactionType = TransactionType.EXPENSE,
    val isRefund: Boolean = false,
    val amount: String = "",
    val description: String = "",
    // Active categories of both types, the most used first; the picker shows those of the type.
    val categories: List<Category> = emptyList(),
    // One choice per type, so switching Expense → Income → Expense keeps what was picked.
    val selectedExpenseCategoryId: Long? = null,
    val selectedIncomeCategoryId: Long? = null,
    val accounts: List<Account> = emptyList(),
    val selectedAccountId: Long? = null,
    val selectedToAccountId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    @param:StringRes val amountError: Int? = null,
    @param:StringRes val descriptionError: Int? = null,
    @param:StringRes val accountError: Int? = null,
    @param:StringRes val toAccountError: Int? = null,
    @param:StringRes val categoryError: Int? = null,

    // True until the saved values are loaded, so the fields do not show defaults first
    // and then jump to the real values (or get typed into and overwritten).
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val isEditing: Boolean get() = editingId != null

    // The switch only matters for an expense; switching to income and back keeps it.
    val isRefundShown: Boolean get() = type == TransactionType.EXPENSE && isRefund

    val savedType: TransactionType
        get() = if (isRefundShown) TransactionType.REFUND else type

    // The categories and the choice for the current type; a transfer or investment has none.
    val categoryType: CategoryType?
        get() = when (type) {
            TransactionType.EXPENSE, TransactionType.REFUND -> CategoryType.EXPENSE
            TransactionType.INCOME -> CategoryType.INCOME
            TransactionType.TRANSFER, TransactionType.INVESTMENT -> null
        }

    val visibleCategories: List<Category>
        get() = categories.filter { it.type == categoryType }

    val selectedCategoryId: Long?
        get() = when (categoryType) {
            CategoryType.EXPENSE -> selectedExpenseCategoryId
            CategoryType.INCOME -> selectedIncomeCategoryId
            null -> null
        }
}
