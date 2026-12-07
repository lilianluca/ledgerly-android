package com.lilianluca.ledgerly.ui.transactionform

import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.testing.FakeAccountRepository
import com.lilianluca.ledgerly.testing.FakeCategoryRepository
import com.lilianluca.ledgerly.testing.FakeTransactionRepository
import com.lilianluca.ledgerly.testing.FakeUserPreferencesRepository
import com.lilianluca.ledgerly.testing.MainDispatcherRule
import com.lilianluca.ledgerly.testing.TestCategories.family
import com.lilianluca.ledgerly.testing.TestCategories.groceries
import com.lilianluca.ledgerly.testing.TestCategories.housing
import com.lilianluca.ledgerly.testing.TestCategories.transport
import com.lilianluca.ledgerly.testing.TestCategories.work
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

    // Already in usage order: groceries are the most used expense, work the most used income.
    private val categories =
        FakeCategoryRepository(listOf(groceries, transport, housing, work, family))
    private val preferences = FakeUserPreferencesRepository(
        lastExpenseCategoryId = transport.id,
        lastAccountId = bank.id
    )

    private fun viewModel(editingId: Long? = null) =
        TransactionFormViewModel(editingId, transactions, accounts, categories, preferences)

    @Test
    fun newForm_startsWithLastUsedCategoryAndAccount() {
        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals(transport.id, state.selectedCategoryId)
        assertEquals(listOf(groceries, transport, housing), state.visibleCategories)
        assertEquals(bank.id, state.selectedAccountId)
        // The other account is ready in case the type changes to a transfer.
        assertEquals(cash.id, state.selectedToAccountId)
    }

    @Test
    fun newForm_withoutLastIncomeCategoryOffersTheMostUsedOne() {
        val viewModel = viewModel()
        viewModel.onTypeChange(TransactionType.INCOME)

        val state = viewModel.uiState.value
        assertEquals(listOf(work, family), state.visibleCategories)
        assertEquals(work.id, state.selectedCategoryId)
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
        viewModel.onCategoryChange(groceries.id)
        viewModel.onAccountChange(cash.id)

        viewModel.save()

        val saved = transactions.transactions.value.single()
        assertEquals(12_050, saved.amount)
        assertEquals("Groceries", saved.description)
        assertEquals(groceries, saved.category)
        assertEquals(cash.id, saved.accountId)
        assertTrue(viewModel.uiState.value.isSaved)
        // The next new transaction starts with these.
        assertEquals(groceries.id, preferences.lastExpenseCategoryId.value)
        assertEquals(cash.id, preferences.lastAccountId.value)
    }

    @Test
    fun save_incomeGetsIncomeCategoryAndRemembersItSeparately() {
        val viewModel = viewModel()
        viewModel.onTypeChange(TransactionType.INCOME)
        viewModel.onAmountChange("1000")
        viewModel.onDescriptionChange("Pocket money")
        viewModel.onCategoryChange(family.id)

        viewModel.save()

        assertEquals(family, transactions.transactions.value.single().category)
        assertEquals(family.id, preferences.lastIncomeCategoryId.value)
        // The expense choice is a separate memory and stays as it was.
        assertEquals(transport.id, preferences.lastExpenseCategoryId.value)
    }

    @Test
    fun switchingTypes_keepsTheChoiceOfEachType() {
        val viewModel = viewModel()
        viewModel.onCategoryChange(housing.id)
        viewModel.onTypeChange(TransactionType.INCOME)
        viewModel.onCategoryChange(family.id)
        viewModel.onTypeChange(TransactionType.EXPENSE)

        assertEquals(housing.id, viewModel.uiState.value.selectedCategoryId)
    }

    @Test
    fun save_transferHasNoCategory() {
        val viewModel = viewModel()
        viewModel.onTypeChange(TransactionType.TRANSFER)
        viewModel.onAmountChange("200")
        viewModel.onDescriptionChange("ATM")

        viewModel.save()

        assertNull(transactions.transactions.value.single().category)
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
        val existing = expense(category = housing)
        transactions.transactions.value = listOf(existing)
        val viewModel = viewModel(editingId = existing.id)

        val loaded = viewModel.uiState.value
        assertTrue(loaded.isEditing)
        assertEquals("500", loaded.amount)
        assertEquals("Rent", loaded.description)
        assertEquals(housing.id, loaded.selectedCategoryId)
        assertEquals(LocalDate.of(2026, 11, 1), loaded.date)

        viewModel.onAmountChange("520")
        viewModel.save()

        assertEquals(listOf(existing.copy(amount = 52_000)), transactions.transactions.value)
        // Editing an old transaction does not change what a new one starts with.
        assertEquals(transport.id, preferences.lastExpenseCategoryId.value)
        assertEquals(bank.id, preferences.lastAccountId.value)
    }

    @Test
    fun edit_archivedCategoryStaysSelectedAndIsKept() {
        val archived = housing.copy(isArchived = true)
        categories.categories.value = listOf(groceries, transport, archived, work)
        val existing = expense(category = archived)
        transactions.transactions.value = listOf(existing)
        val viewModel = viewModel(editingId = existing.id)

        val loaded = viewModel.uiState.value
        assertTrue(archived in loaded.visibleCategories)
        assertEquals(archived.id, loaded.selectedCategoryId)

        viewModel.save()

        assertEquals(archived, transactions.transactions.value.single().category)
    }

    @Test
    fun edit_oldIncomeWithoutCategoryAsksForOne() {
        val existing = Transaction(
            id = 8,
            amount = 100_000,
            description = "Salary",
            category = null,
            date = LocalDate.of(2026, 11, 10),
            type = TransactionType.INCOME,
            accountId = bank.id
        )
        transactions.transactions.value = listOf(existing)
        val viewModel = viewModel(editingId = existing.id)
        assertNull(viewModel.uiState.value.selectedCategoryId)

        viewModel.save()

        assertEquals(R.string.error_category_required, viewModel.uiState.value.categoryError)
        assertEquals(listOf(existing), transactions.transactions.value)

        viewModel.onCategoryChange(work.id)
        viewModel.save()

        assertEquals(work, transactions.transactions.value.single().category)
    }

    @Test
    fun edit_missingTransactionClosesTheForm() {
        assertTrue(viewModel(editingId = 99).uiState.value.isSaved)
    }

    private fun expense(category: Category) = Transaction(
        id = 7,
        amount = 50_000,
        description = "Rent",
        category = category,
        date = LocalDate.of(2026, 11, 1),
        type = TransactionType.EXPENSE,
        accountId = cash.id
    )

    @Test
    fun save_expenseWithRefundSwitchIsSavedAsRefund() {
        val viewModel = viewModel()
        viewModel.onAmountChange("588,48")
        viewModel.onDescriptionChange("Google One refund")
        viewModel.onCategoryChange(groceries.id)
        viewModel.onRefundChange(true)

        viewModel.save()

        val saved = transactions.transactions.value.single()
        assertEquals(TransactionType.REFUND, saved.type)
        assertEquals(58_848, saved.amount)
        assertEquals(groceries, saved.category)
    }

    @Test
    fun save_investmentHasNoCategory() {
        val viewModel = viewModel()
        viewModel.onTypeChange(TransactionType.INVESTMENT)
        viewModel.onAmountChange("750")
        viewModel.onDescriptionChange("ETF")

        viewModel.save()

        val saved = transactions.transactions.value.single()
        assertEquals(TransactionType.INVESTMENT, saved.type)
        assertEquals(75_000, saved.amount)
        assertEquals(null, saved.category)
        assertEquals(null, saved.toAccountId)
    }

    @Test
    fun refundSwitch_onlyAppliesToExpenses() {
        val viewModel = viewModel()
        viewModel.onRefundChange(true)
        viewModel.onTypeChange(TransactionType.INCOME)

        assertEquals(TransactionType.INCOME, viewModel.uiState.value.savedType)
        // Back on expense, the switch is still on.
        viewModel.onTypeChange(TransactionType.EXPENSE)
        assertEquals(TransactionType.REFUND, viewModel.uiState.value.savedType)
    }

    @Test
    fun edit_refundOpensAsExpenseWithSwitchOn() {
        val existing = expense(category = housing).copy(type = TransactionType.REFUND)
        transactions.transactions.value = listOf(existing)
        val viewModel = viewModel(editingId = existing.id)

        val loaded = viewModel.uiState.value
        assertEquals(TransactionType.EXPENSE, loaded.type)
        assertTrue(loaded.isRefund)
        assertEquals(housing.id, loaded.selectedCategoryId)

        viewModel.save()

        assertEquals(listOf(existing), transactions.transactions.value)
    }
}
