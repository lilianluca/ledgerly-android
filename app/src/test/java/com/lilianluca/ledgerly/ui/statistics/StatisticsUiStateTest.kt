package com.lilianluca.ledgerly.ui.statistics

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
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
        category = if (type == TransactionType.EXPENSE) Category.FOOD else null,
        date = date,
        type = type,
        accountId = 1,
        toAccountId = if (type == TransactionType.TRANSFER) 2 else null
    )

    private fun expense(amount: Long, date: LocalDate) =
        transaction(TransactionType.EXPENSE, amount, date)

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
}
