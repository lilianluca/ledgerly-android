package com.lilianluca.ledgerly.ui.transactions

import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.testing.TestCategories
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionsUiStateTest {
    private val december = YearMonth.of(2026, 12)
    private var nextId = 1L

    private fun expense(amount: Long, date: LocalDate) = Transaction(
        id = nextId++,
        amount = amount,
        description = "Expense",
        category = TestCategories.groceries,
        date = date,
        type = TransactionType.EXPENSE,
        accountId = 1
    )

    private fun income(amount: Long, date: LocalDate) = Transaction(
        id = nextId++,
        amount = amount,
        description = "Income",
        category = null,
        date = date,
        type = TransactionType.INCOME,
        accountId = 1
    )

    private fun transfer(amount: Long, date: LocalDate) = Transaction(
        id = nextId++,
        amount = amount,
        description = "Transfer",
        category = null,
        date = date,
        type = TransactionType.TRANSFER,
        accountId = 1,
        toAccountId = 2
    )

    @Test
    fun monthTotals_countOnlyTransactionsOfCurrentMonth() {
        val state = TransactionsUiState(
            transactions = listOf(
                expense(10_000, LocalDate.of(2026, 12, 5)),
                expense(5_000, LocalDate.of(2026, 12, 1)),
                expense(99_900, LocalDate.of(2026, 11, 30)),
                income(100_000, LocalDate.of(2026, 12, 1)),
                income(77_700, LocalDate.of(2025, 12, 1))
            ),
            currentMonth = december
        )

        assertEquals(15_000, state.monthSpent)
        assertEquals(100_000, state.monthIncome)
    }

    @Test
    fun monthTotals_ignoreTransfers() {
        val state = TransactionsUiState(
            transactions = listOf(transfer(50_000, LocalDate.of(2026, 12, 3))),
            currentMonth = december
        )

        assertEquals(0, state.monthSpent)
        assertEquals(0, state.monthIncome)
    }

    @Test
    fun monthSpentPercent_isShareOfIncome() {
        val state = TransactionsUiState(
            transactions = listOf(
                expense(34_000, LocalDate.of(2026, 12, 2)),
                income(100_000, LocalDate.of(2026, 12, 1))
            ),
            currentMonth = december
        )

        assertEquals(34, state.monthSpentPercent)
    }

    @Test
    fun monthSpentPercent_canBeOverHundred() {
        val state = TransactionsUiState(
            transactions = listOf(
                expense(150_000, LocalDate.of(2026, 12, 2)),
                income(100_000, LocalDate.of(2026, 12, 1))
            ),
            currentMonth = december
        )

        assertEquals(150, state.monthSpentPercent)
    }

    @Test
    fun monthSpentPercent_isNullWithoutIncome() {
        val state = TransactionsUiState(
            transactions = listOf(expense(10_000, LocalDate.of(2026, 12, 2))),
            currentMonth = december
        )

        assertNull(state.monthSpentPercent)
    }

    @Test
    fun transactionsByDay_keepsOrderOfList() {
        val newest = expense(100, LocalDate.of(2026, 12, 5))
        val sameDay = expense(200, LocalDate.of(2026, 12, 5))
        val older = expense(300, LocalDate.of(2026, 12, 3))
        val state = TransactionsUiState(transactions = listOf(newest, sameDay, older))

        assertEquals(
            listOf(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 3)),
            state.transactionsByDay.keys.toList()
        )
        assertEquals(listOf(newest, sameDay), state.transactionsByDay[LocalDate.of(2026, 12, 5)])
    }

    @Test
    fun totalBalance_sumsAllAccountsIncludingNegative() {
        val state = TransactionsUiState(
            accounts = listOf(
                Account(id = 1, name = "Cash", type = AccountType.CASH, balance = 150_000),
                Account(id = 2, name = "Bank", type = AccountType.CHECKING, balance = 2_500_000),
                Account(id = 3, name = "Card", type = AccountType.CASH, balance = -250_000)
            )
        )

        assertEquals(2_400_000L, state.totalBalance)
    }

    @Test
    fun monthSpent_isNetOfRefunds() {
        val refund = expense(3_000, december.atDay(4)).copy(type = TransactionType.REFUND)
        val state = TransactionsUiState(
            transactions = listOf(expense(10_000, december.atDay(2)), refund),
            currentMonth = december
        )

        assertEquals(7_000, state.monthSpent)
        assertEquals(0, state.monthIncome)
    }
}
