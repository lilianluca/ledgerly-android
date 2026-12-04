package com.lilianluca.ledgerly.ui

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.AccountType

val AccountType.labelRes: Int
    @StringRes get() = when (this) {
        AccountType.CASH -> R.string.account_type_cash
        AccountType.CHECKING -> R.string.account_type_checking
        AccountType.SAVINGS -> R.string.account_type_savings
    }
