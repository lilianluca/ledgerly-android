package com.lilianluca.ledgerly.ui

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.TransactionType

val TransactionType.labelRes: Int
    @StringRes get() = when (this) {
        TransactionType.EXPENSE -> R.string.transaction_type_expense
        TransactionType.INCOME -> R.string.transaction_type_income
        TransactionType.TRANSFER -> R.string.transaction_type_transfer
        TransactionType.REFUND -> R.string.transaction_type_refund
        TransactionType.INVESTMENT -> R.string.transaction_type_investment
    }
