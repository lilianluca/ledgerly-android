package com.lilianluca.ledgerly.ui.statistics

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.YearMonth
import kotlin.math.roundToInt

data class StatisticsUiState(
    val transactions: List<Transaction> = emptyList(),
    val selectedMonth: YearMonth = YearMonth.now(),
    // A parameter, not YearMonth.now() inside the properties, so tests can choose "today".
    val currentMonth: YearMonth = YearMonth.now(),
    // The % | Kč toggle: how changes against the previous month are shown.
    val changesInCrowns: Boolean = false,
    // True only for the initial value, until the database answers for the first time;
    // until then an empty list would wrongly read as "you have nothing yet".
    val isLoading: Boolean = false
) {
    val previousMonth: YearMonth = selectedMonth.minusMonths(1)

    // Transfers are left out everywhere: they only move money between accounts.
    val expenses: Long = total(selectedMonth, TransactionType.EXPENSE)
    val income: Long = total(selectedMonth, TransactionType.INCOME)

    // What is left from the income; negative when more was spent than earned.
    val remaining: Long = income - expenses

    // Expenses split by the category's "essential" switch (needs vs wants).
    val essentialExpenses: Long = transactions
        .filter {
            it.type == TransactionType.EXPENSE &&
                YearMonth.from(it.date) == selectedMonth &&
                it.category?.isEssential == true
        }
        .sumOf { it.amount }
    val discretionaryExpenses: Long = expenses - essentialExpenses

    // Part of the income that was left, rounded; negative when more was spent than came in,
    // null without income (a part of nothing has no percentage).
    val savingsRatePercent: Int? =
        if (income > 0) (remaining * 100.0 / income).roundToInt() else null

    val previousExpenses: Long = total(previousMonth, TransactionType.EXPENSE)

    // Change of expenses against the previous month, in hellers and in percent.
    val expenseChange: Long = expenses - previousExpenses

    // Null when the previous month has no expenses: a change from zero has no percentage.
    val expenseChangePercent: Int? = percentChange(expenses, previousExpenses)

    // Expense categories of the month, the largest first; categories with no spending are left out.
    val categories: List<CategoryStats> = run {
        val current = categoryTotals(selectedMonth)
        val previous = categoryTotals(previousMonth)
        current.map { (category, amount) ->
            CategoryStats(
                category = category,
                amount = amount,
                sharePercent = (amount * 100.0 / expenses).roundToInt(),
                previousAmount = previous[category] ?: 0
            )
        }.sortedByDescending { it.amount }
    }

    // The bars are relative to the largest category, so it fills its row.
    val largestCategoryAmount: Long = categories.maxOfOrNull { it.amount } ?: 0

    // Six months ending with the selected one, the oldest first; months without data are zero.
    val lastSixMonths: List<MonthTotals> = (CHART_MONTHS - 1 downTo 0).map { back ->
        val month = selectedMonth.minusMonths(back.toLong())
        MonthTotals(
            month = month,
            income = total(month, TransactionType.INCOME),
            expenses = total(month, TransactionType.EXPENSE)
        )
    }

    // The largest expenses of the month; the newer one first when two are equal.
    val topExpenses: List<Transaction> = transactions
        .filter { it.type == TransactionType.EXPENSE && YearMonth.from(it.date) == selectedMonth }
        .sortedWith(compareByDescending<Transaction> { it.amount }.thenByDescending { it.date })
        .take(TOP_EXPENSES)

    // There is nothing to see before the first transaction, nor after this month.
    private val firstMonth: YearMonth =
        transactions.minOfOrNull { YearMonth.from(it.date) }?.coerceAtMost(currentMonth)
            ?: currentMonth
    val canGoToPrevious: Boolean = selectedMonth > firstMonth
    val canGoToNext: Boolean = selectedMonth < currentMonth

    private fun categoryTotals(month: YearMonth): Map<Category, Long> = transactions
        .filter { it.type == TransactionType.EXPENSE && YearMonth.from(it.date) == month }
        .groupBy { it.category }
        .mapValues { (_, items) -> items.sumOf { it.amount } }
        // Every expense has a category; the filter only satisfies the non-null type.
        .mapNotNull { (category, amount) -> category?.let { it to amount } }
        .toMap()

    private fun total(month: YearMonth, type: TransactionType): Long = transactions
        .filter { it.type == type && YearMonth.from(it.date) == month }
        .sumOf { it.amount }
}

data class CategoryStats(
    val category: Category,
    val amount: Long,
    // Part of the month's expenses, rounded; the parts may not add up to exactly 100.
    val sharePercent: Int,
    val previousAmount: Long
) {
    val change: Long = amount - previousAmount

    // Null for a category with no spending in the previous month.
    val changePercent: Int? = percentChange(amount, previousAmount)
}

private fun percentChange(current: Long, previous: Long): Int? =
    if (previous > 0) ((current - previous) * 100.0 / previous).roundToInt() else null

data class MonthTotals(val month: YearMonth, val income: Long, val expenses: Long)

private const val CHART_MONTHS = 6
private const val TOP_EXPENSES = 5
