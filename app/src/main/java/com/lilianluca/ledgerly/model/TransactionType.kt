package com.lilianluca.ledgerly.model

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,

    // Money back for an expense (a return, an overpayment): it comes into the account like
    // income, but belongs to an expense category and lowers that category's spending.
    REFUND
}
