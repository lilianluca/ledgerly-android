package com.lilianluca.ledgerly.ui.statistics

import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.YearMonth
import kotlin.math.roundToInt

data class StatisticsUiState(
    val transactions: List<Transaction> = emptyList(),
    val selectedMonth: YearMonth = YearMonth.now(),
    // A parameter, not YearMonth.now() inside the properties, so tests can choose "today".
    val currentMonth: YearMonth = YearMonth.now()
) {
    val previousMonth: YearMonth = selectedMonth.minusMonths(1)

    // Transfers are left out everywhere: they only move money between accounts.
    val expenses: Long = total(selectedMonth, TransactionType.EXPENSE)
    val income: Long = total(selectedMonth, TransactionType.INCOME)

    // What is left from the income; negative when more was spent than earned.
    val remaining: Long = income - expenses

    val previousExpenses: Long = total(previousMonth, TransactionType.EXPENSE)

    // Change of expenses against the previous month, in hellers and in percent.
    val expenseChange: Long = expenses - previousExpenses

    // Null when the previous month has no expenses: a change from zero has no percentage.
    val expenseChangePercent: Int? = if (previousExpenses > 0) {
        (expenseChange * 100.0 / previousExpenses).roundToInt()
    } else {
        null
    }

    // There is nothing to see before the first transaction, nor after this month.
    private val firstMonth: YearMonth =
        transactions.minOfOrNull { YearMonth.from(it.date) }?.coerceAtMost(currentMonth)
            ?: currentMonth
    val canGoToPrevious: Boolean = selectedMonth > firstMonth
    val canGoToNext: Boolean = selectedMonth < currentMonth

    private fun total(month: YearMonth, type: TransactionType): Long = transactions
        .filter { it.type == type && YearMonth.from(it.date) == month }
        .sumOf { it.amount }
}
