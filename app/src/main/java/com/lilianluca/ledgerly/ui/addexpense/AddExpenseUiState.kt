package com.lilianluca.ledgerly.ui.addexpense

import com.lilianluca.ledgerly.model.Category

data class AddExpenseUiState(
    val amount: String = "",
    val description: String = "",
    val category: Category = Category.FOOD,
    val amountError: String? = null,
    val descriptionError: String? = null,

    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
