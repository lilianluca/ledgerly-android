package com.lilianluca.ledgerly.ui.transactionform

import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.testing.FakeAccountRepository
import com.lilianluca.ledgerly.testing.FakeTransactionRepository
import com.lilianluca.ledgerly.testing.FakeUserPreferencesRepository
import com.lilianluca.ledgerly.testing.MainDispatcherRule
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TransactionFormViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val cash = Account(1, "Cash", AccountType.CASH, balance = 0)
    private val bank = Account(2, "Bank", AccountType.CHECKING, balance = 0)

    private val transactions = FakeTransactionRepository()
    private val accounts = FakeAccountRepository(listOf(cash, bank))
    private val preferences = FakeUserPreferencesRepository(
        lastCategory = Category.TRANSPORT,
        lastAccountId = bank.id
    )

    private fun viewModel(editingId: Long? = null) =
        TransactionFormViewModel(editingId, transactions, accounts, preferences)

    @Test
    fun newForm_startsWithLastUsedCategoryAndAccount() {
        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals(Category.TRANSPORT, state.category)
        assertEquals(bank.id, state.selectedAccountId)
        // The other account is ready in case the type changes to a transfer.
        assertEquals(cash.id, state.selectedToAccountId)
    }

    @Test
    fun save_invalidInputShowsErrorsAndSavesNothing() {
        val viewModel = viewModel()
        viewModel.onAmountChange("abc")
        viewModel.onDescriptionChange("   ")

        viewModel.save()

        val state = viewModel.uiState.value
        assertEquals(R.string.error_amount_invalid, state.amountError)
        assertEquals(R.string.error_description_empty, state.descriptionError)
        assertFalse(state.isSaved)
        assertTrue(transactions.transactions.value.isEmpty())
    }

    @Test
    fun save_newExpenseIsAddedAndRemembered() {
        val viewModel = viewModel()
        viewModel.onAmountChange("120,50")
        viewModel.onDescriptionChange(" Groceries ")
        viewModel.onCategoryChange(Category.FOOD)
        viewModel.onAccountChange(cash.id)

        viewModel.save()

        val saved = transactions.transactions.value.single()
        assertEquals(12_050, saved.amount)
        assertEquals("Groceries", saved.description)
        assertEquals(Category.FOOD, saved.category)
        assertEquals(cash.id, saved.accountId)
        assertTrue(viewModel.uiState.value.isSaved)
        // The next new transaction starts with these.
        assertEquals(Category.FOOD, preferences.lastCategory.value)
        assertEquals(cash.id, preferences.lastAccountId.value)
    }

    @Test
    fun save_incomeHasNoCategoryAndKeepsLastCategory() {
        val viewModel = viewModel()
        viewModel.onTypeChange(TransactionType.INCOME)
        viewModel.onAmountChange("1000")
        viewModel.onDescriptionChange("Salary")

        viewModel.save()

        assertNull(transactions.transactions.value.single().category)
        assertEquals(Category.TRANSPORT, preferences.lastCategory.value)
    }

    @Test
    fun transfer_pickingTheOtherSideSwapsAccounts() {
        val viewModel = viewModel()
        viewModel.onTypeChange(TransactionType.TRANSFER)

        // From is Bank, to is Cash; choosing Bank as the target swaps them.
        viewModel.onToAccountChange(bank.id)

        val state = viewModel.uiState.value
        assertEquals(cash.id, state.selectedAccountId)
        assertEquals(bank.id, state.selectedToAccountId)
    }

    @Test
    fun edit_loadsTransactionAndUpdatesItWithoutTouchingPreferences() {
        val existing = Transaction(
            id = 7,
            amount = 50_000,
            description = "Rent",
            category = Category.HOUSING,
            date = LocalDate.of(2026, 11, 1),
            type = TransactionType.EXPENSE,
            accountId = cash.id
        )
        transactions.transactions.value = listOf(existing)
        val viewModel = viewModel(editingId = existing.id)

        val loaded = viewModel.uiState.value
        assertTrue(loaded.isEditing)
        assertEquals("500", loaded.amount)
        assertEquals("Rent", loaded.description)
        assertEquals(LocalDate.of(2026, 11, 1), loaded.date)

        viewModel.onAmountChange("520")
        viewModel.save()

        assertEquals(listOf(existing.copy(amount = 52_000)), transactions.transactions.value)
        // Editing an old transaction does not change what a new one starts with.
        assertEquals(Category.TRANSPORT, preferences.lastCategory.value)
        assertEquals(bank.id, preferences.lastAccountId.value)
    }

    @Test
    fun edit_missingTransactionClosesTheForm() {
        assertTrue(viewModel(editingId = 99).uiState.value.isSaved)
    }
}
