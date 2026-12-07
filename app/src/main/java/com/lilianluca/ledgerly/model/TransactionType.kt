package com.lilianluca.ledgerly.model

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,

    // Money back for an expense (a return, an overpayment): it comes into the account like
    // income, but belongs to an expense category and lowers that category's spending.
    REFUND,

    // Money put into investments: it leaves the account like an expense, but it is not spent,
    // so it has no category and stays out of the expense statistics.
    INVESTMENT
}
