package com.lilianluca.ledgerly.ui.transactions

import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.model.netSpendingByCategory
import java.time.LocalDate
import java.time.YearMonth

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val accounts: List<Account> = emptyList(),
    // A parameter, not YearMonth.now() inside the properties, so tests can choose the month.
    val currentMonth: YearMonth = YearMonth.now(),
    // Includes archived accounts, which are not in accounts: their transactions keep the name.
    val accountNames: Map<Long, String> = accounts.associate { it.id to it.name },
    // True only for the initial value, until the database answers for the first time;
    // until then an empty list would wrongly read as "you have nothing yet".
    val isLoading: Boolean = false
) {
    val totalBalance: Long = accounts.sumOf { it.balance }

    private val monthTransactions = transactions.filter { YearMonth.from(it.date) == currentMonth }

    // Net of refunds, the same way as in the statistics.
    val monthSpent = monthTransactions.netSpendingByCategory().values.sum()

    val monthIncome = monthTransactions
        .filter { it.type == TransactionType.INCOME }
        .sumOf { it.amount }

    // How much of this month's income was spent; null when there is no income to compare with.
    val monthSpentPercent: Int? = if (monthIncome > 0) {
        (monthSpent * 100 / monthIncome).toInt()
    } else {
        null
    }

    // groupBy keeps the order of the list, which is already sorted from the newest day.
    val transactionsByDay: Map<LocalDate, List<Transaction>> = transactions.groupBy { it.date }
}
