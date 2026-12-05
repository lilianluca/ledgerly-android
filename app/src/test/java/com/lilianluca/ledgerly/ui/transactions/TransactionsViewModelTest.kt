package com.lilianluca.ledgerly.ui.transactions

import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.testing.FakeAccountRepository
import com.lilianluca.ledgerly.testing.FakeTransactionRepository
import com.lilianluca.ledgerly.testing.MainDispatcherRule
import com.lilianluca.ledgerly.testing.TestCategories
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TransactionsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val coffee = Transaction(
        id = 3,
        amount = 6_500,
        description = "Coffee",
        category = TestCategories.groceries,
        date = LocalDate.of(2026, 12, 1),
        type = TransactionType.EXPENSE,
        accountId = 1
    )
    private val repository = FakeTransactionRepository(listOf(coffee))

    // Lazy: created inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy { TransactionsViewModel(repository, FakeAccountRepository()) }

    @Test
    fun delete_removesAndKeepsItForUndo() {
        viewModel.deleteTransaction(coffee.id)

        assertTrue(repository.transactions.value.isEmpty())
        assertEquals(coffee, viewModel.recentlyDeleted.value)
    }

    @Test
    fun undo_bringsBackTheSameTransaction() {
        viewModel.deleteTransaction(coffee.id)

        viewModel.undoDelete()

        assertEquals(listOf(coffee), repository.transactions.value)
        assertNull(viewModel.recentlyDeleted.value)
    }

    @Test
    fun clear_afterSnackbarKeepsTheDelete() {
        viewModel.deleteTransaction(coffee.id)

        viewModel.clearRecentlyDeleted()
        viewModel.undoDelete()

        assertTrue(repository.transactions.value.isEmpty())
    }
}
