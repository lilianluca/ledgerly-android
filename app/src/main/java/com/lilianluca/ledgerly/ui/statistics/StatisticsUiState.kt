package com.lilianluca.ledgerly.ui.statistics

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.model.netSpendingByCategory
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
    // Expenses are net of refunds, category by category (see netSpendingByCategory).
    private val currentSpending: Map<Category, Long> = spending(selectedMonth)
    val expenses: Long = currentSpending.values.sum()
    val income: Long = total(selectedMonth, TransactionType.INCOME)

    // Money put into investments: not spending, so it is in no category and not in expenses.
    val invested: Long = total(selectedMonth, TransactionType.INVESTMENT)

    // What is really left from the income, after expenses and investments; negative when more
    // went out than came in. Investments are not counted as saved: they can lose value.
    val remaining: Long = income - expenses - invested

    // Expenses split by the category's "essential" switch (needs vs wants).
    val essentialExpenses: Long = currentSpending
        .filterKeys { it.isEssential }
        .values
        .sum()
    val discretionaryExpenses: Long = expenses - essentialExpenses

    // Part of the income that was left, rounded; negative when more was spent than came in,
    // null without income (a part of nothing has no percentage).
    val savingsRatePercent: Int? =
        if (income > 0) (remaining * 100.0 / income).roundToInt() else null

    private val previousSpending: Map<Category, Long> = spending(previousMonth)
    val previousExpenses: Long = previousSpending.values.sum()

    // Change of expenses against the previous month, in hellers and in percent.
    val expenseChange: Long = expenses - previousExpenses

    // Null when the previous month has no expenses: a change from zero has no percentage.
    val expenseChangePercent: Int? = percentChange(expenses, previousExpenses)

    // Expense categories of the month, the largest first; categories with no spending are
    // left out. One whose refunds covered its expenses stays, with 0 and a 0 % share.
    val categories: List<CategoryStats> = currentSpending.map { (category, amount) ->
        CategoryStats(
            category = category,
            amount = amount,
            sharePercent = if (expenses > 0) (amount * 100.0 / expenses).roundToInt() else 0,
            previousAmount = previousSpending[category] ?: 0
        )
    }.sortedByDescending { it.amount }

    // The bars are relative to the largest category, so it fills its row.
    val largestCategoryAmount: Long = categories.maxOfOrNull { it.amount } ?: 0

    // Six months ending with the selected one, the oldest first; months without data are zero.
    val lastSixMonths: List<MonthTotals> = (CHART_MONTHS - 1 downTo 0).map { back ->
        val month = selectedMonth.minusMonths(back.toLong())
        MonthTotals(
            month = month,
            income = total(month, TransactionType.INCOME),
            expenses = spending(month).values.sum()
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

    private fun spending(month: YearMonth): Map<Category, Long> = transactions
        .filter { YearMonth.from(it.date) == month }
        .netSpendingByCategory()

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
