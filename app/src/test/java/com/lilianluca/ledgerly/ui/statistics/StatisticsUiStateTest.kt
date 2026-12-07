package com.lilianluca.ledgerly.ui.statistics

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.testing.TestCategories
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsUiStateTest {
    private val december = YearMonth.of(2026, 12)
    private val november = YearMonth.of(2026, 11)
    private var nextId = 1L

    private fun transaction(type: TransactionType, amount: Long, date: LocalDate) = Transaction(
        id = nextId++,
        amount = amount,
        description = type.name,
        category = if (type == TransactionType.EXPENSE) TestCategories.groceries else null,
        date = date,
        type = type,
        accountId = 1,
        toAccountId = if (type == TransactionType.TRANSFER) 2 else null
    )

    private fun expense(
        amount: Long,
        date: LocalDate,
        category: Category = TestCategories.groceries
    ) = transaction(TransactionType.EXPENSE, amount, date).copy(category = category)

    private fun income(amount: Long, date: LocalDate) =
        transaction(TransactionType.INCOME, amount, date)

    private fun transfer(amount: Long, date: LocalDate) =
        transaction(TransactionType.TRANSFER, amount, date)

    private fun state(vararg transactions: Transaction, selected: YearMonth = december) =
        StatisticsUiState(
            transactions = transactions.toList(),
            selectedMonth = selected,
            currentMonth = december
        )

    @Test
    fun totals_onlySelectedMonthAndWithoutTransfers() {
        val state = state(
            expense(10_000, december.atDay(1)),
            expense(5_000, december.atEndOfMonth()),
            income(100_000, december.atDay(2)),
            transfer(50_000, december.atDay(3)),
            expense(99_999, november.atDay(30))
        )

        assertEquals(15_000, state.expenses)
        assertEquals(100_000, state.income)
        assertEquals(85_000, state.remaining)
    }

    @Test
    fun remaining_isNegativeWhenSpendingMoreThanIncome() {
        val state = state(expense(30_000, december.atDay(1)), income(10_000, december.atDay(1)))

        assertEquals(-20_000, state.remaining)
    }

    @Test
    fun expenseChange_againstPreviousMonth() {
        val state = state(
            expense(11_200, december.atDay(5)),
            expense(10_000, november.atDay(5))
        )

        assertEquals(10_000, state.previousExpenses)
        assertEquals(1_200, state.expenseChange)
        assertEquals(12, state.expenseChangePercent)
    }

    @Test
    fun expenseChangePercent_isRoundedAndCanBeNegative() {
        // 2/3 less = -66.67 %, rounded to -67 %.
        val state = state(expense(1_000, december.atDay(5)), expense(3_000, november.atDay(5)))

        assertEquals(-67, state.expenseChangePercent)
    }

    @Test
    fun expenseChangePercent_isNullWithoutPreviousExpenses() {
        val state = state(expense(1_000, december.atDay(5)), income(5_000, november.atDay(5)))

        assertNull(state.expenseChangePercent)
        assertEquals(1_000, state.expenseChange)
    }

    @Test
    fun navigation_stopsAtCurrentMonthAndAtFirstTransaction() {
        val transactions =
            arrayOf(expense(1_000, november.atDay(5)), expense(1_000, december.atDay(5)))

        val current = state(*transactions)
        assertTrue(current.canGoToPrevious)
        assertFalse(current.canGoToNext)

        val first = state(*transactions, selected = november)
        assertFalse(first.canGoToPrevious)
        assertTrue(first.canGoToNext)
    }

    @Test
    fun navigation_withoutTransactionsStaysInCurrentMonth() {
        val state = state()

        assertFalse(state.canGoToPrevious)
        assertFalse(state.canGoToNext)
        assertEquals(0, state.expenses)
        assertNull(state.expenseChangePercent)
    }

    @Test
    fun categories_largestFirstWithShares() {
        val state = state(
            expense(2_000, december.atDay(1), TestCategories.groceries),
            expense(6_000, december.atDay(2), TestCategories.housing),
            expense(2_000, december.atDay(3), TestCategories.groceries),
            income(50_000, december.atDay(1)),
            transfer(9_000, december.atDay(1)),
            expense(7_000, november.atDay(1), TestCategories.transport)
        )

        assertEquals(
            listOf(TestCategories.housing, TestCategories.groceries),
            state.categories.map {
                it.category
            }
        )
        assertEquals(listOf(6_000L, 4_000L), state.categories.map { it.amount })
        assertEquals(listOf(60, 40), state.categories.map { it.sharePercent })
        assertEquals(6_000, state.largestCategoryAmount)
    }

    @Test
    fun categories_changeAgainstPreviousMonth() {
        val state = state(
            expense(10_800, december.atDay(1), TestCategories.groceries),
            expense(10_000, november.atDay(1), TestCategories.groceries),
            expense(500, december.atDay(1), TestCategories.entertainment)
        )
        val food = state.categories.first { it.category == TestCategories.groceries }
        val entertainment = state.categories.first { it.category == TestCategories.entertainment }

        assertEquals(800, food.change)
        assertEquals(8, food.changePercent)
        // Nothing in November: no percentage to show.
        assertEquals(0, entertainment.previousAmount)
        assertNull(entertainment.changePercent)
    }

    @Test
    fun categories_emptyWithoutExpenses() {
        val state = state(income(50_000, december.atDay(1)))

        assertTrue(state.categories.isEmpty())
        assertEquals(0, state.largestCategoryAmount)
    }

    @Test
    fun lastSixMonths_endWithSelectedMonthOldestFirst() {
        val state = state(
            income(40_000, december.atDay(1)),
            expense(15_000, december.atDay(2)),
            expense(20_000, YearMonth.of(2026, 7).atDay(10)),
            // Seven months back: outside the chart.
            expense(99_000, YearMonth.of(2026, 5).atDay(10))
        )

        assertEquals(
            (7..12).map { YearMonth.of(2026, it) },
            state.lastSixMonths.map { it.month }
        )
        assertEquals(
            MonthTotals(december, income = 40_000, expenses = 15_000),
            state.lastSixMonths.last()
        )
        assertEquals(20_000, state.lastSixMonths.first().expenses)
        assertEquals(0, state.lastSixMonths[2].expenses)
    }

    @Test
    fun topExpenses_fiveLargestOfSelectedMonth() {
        val amounts = listOf(300L, 100L, 700L, 500L, 200L, 600L)
        val state = state(
            *amounts.mapIndexed { day, amount ->
                expense(amount, december.atDay(day + 1))
            }.toTypedArray(),
            income(10_000, december.atDay(1)),
            expense(9_000, november.atDay(1))
        )

        assertEquals(listOf(700L, 600L, 500L, 300L, 200L), state.topExpenses.map { it.amount })
    }

    @Test
    fun topExpenses_equalAmountsNewerFirst() {
        val older = expense(500, december.atDay(1))
        val newer = expense(500, december.atDay(9))

        assertEquals(listOf(newer, older), state(older, newer).topExpenses)
    }

    @Test
    fun essentialAndDiscretionary_splitByCategorySwitch() {
        val state = state(
            expense(10_000, december.atDay(1), TestCategories.groceries),
            expense(3_000, december.atDay(2), TestCategories.entertainment),
            expense(50_000, november.atDay(5), TestCategories.entertainment)
        )

        assertEquals(10_000, state.essentialExpenses)
        assertEquals(3_000, state.discretionaryExpenses)
    }

    @Test
    fun savingsRate_partOfIncomeLeft() {
        val state = state(
            income(4_500_000, december.atDay(1)),
            expense(1_537_190, december.atDay(2))
        )

        assertEquals(66, state.savingsRatePercent)
    }

    @Test
    fun savingsRate_negativeWhenOverspent() {
        val state = state(
            income(4_500_000, december.atDay(1)),
            expense(5_230_000, december.atDay(2))
        )

        assertEquals(-16, state.savingsRatePercent)
    }

    @Test
    fun savingsRate_nullWithoutIncome() {
        assertNull(state(expense(10_000, december.atDay(1))).savingsRatePercent)
    }

    private fun investment(amount: Long, date: LocalDate) =
        transaction(TransactionType.INVESTMENT, amount, date)

    @Test
    fun investments_areNotExpensesButLowerWhatIsLeft() {
        val state = state(
            income(4_500_000, december.atDay(1)),
            expense(1_537_190, december.atDay(2)),
            investment(171_934, december.atDay(3)),
            investment(50_000, november.atDay(3))
        )

        assertEquals(1_537_190, state.expenses)
        assertEquals(171_934, state.invested)
        assertEquals(2_790_876, state.remaining)
        // Invested money is not counted as saved: 27 908,76 of 45 000 is 62 %.
        assertEquals(62, state.savingsRatePercent)
        assertEquals(listOf(1_537_190L), state.categories.map { it.amount })
        assertEquals(1_537_190, state.lastSixMonths.last().expenses)
    }

    @Test
    fun investments_overTheIncomeMakeTheMonthOverspent() {
        val state = state(
            income(4_500_000, december.atDay(1)),
            expense(3_830_000, december.atDay(2)),
            investment(1_000_000, december.atDay(3))
        )

        assertEquals(-330_000, state.remaining)
        assertEquals(-7, state.savingsRatePercent)
    }

    private fun refund(amount: Long, date: LocalDate, category: Category) =
        expense(amount, date, category).copy(type = TransactionType.REFUND)

    @Test
    fun refunds_lowerTheirCategoryAndAllTotals() {
        val state = state(
            income(4_500_000, december.atDay(1)),
            expense(59_999, december.atDay(2), TestCategories.entertainment),
            refund(58_848, december.atDay(5), TestCategories.entertainment),
            expense(10_000, december.atDay(3), TestCategories.groceries)
        )

        assertEquals(11_151, state.expenses)
        assertEquals(
            1_151,
            state.categories.single {
                it.category == TestCategories.entertainment
            }.amount
        )
        assertEquals(1_151, state.discretionaryExpenses)
        assertEquals(11_151, state.lastSixMonths.last().expenses)
        // A refund is not income, and not one of the largest expenses.
        assertEquals(4_500_000, state.income)
        assertTrue(state.topExpenses.none { it.type == TransactionType.REFUND })
    }

    @Test
    fun refunds_largerThanTheMonthsSpendingCountAsZero() {
        val state = state(
            expense(10_000, december.atDay(3), TestCategories.groceries),
            // Paid in November, refunded in December.
            expense(58_848, november.atDay(20), TestCategories.entertainment),
            refund(58_848, december.atDay(5), TestCategories.entertainment)
        )

        assertEquals(10_000, state.expenses)
        val refunded = state.categories.single { it.category == TestCategories.entertainment }
        assertEquals(0, refunded.amount)
        assertEquals(0, refunded.sharePercent)
        assertEquals(100, state.categories.first().sharePercent)
    }

    @Test
    fun refunds_onlyRefundedMonthHasNoDivisionByZero() {
        val state = state(refund(5_000, december.atDay(5), TestCategories.entertainment))

        assertEquals(0, state.expenses)
        assertEquals(0, state.categories.single().sharePercent)
    }
}
