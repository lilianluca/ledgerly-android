package com.lilianluca.ledgerly.ui.categories

import com.lilianluca.ledgerly.data.CategoryRemoval
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.testing.FakeCategoryRepository
import com.lilianluca.ledgerly.testing.MainDispatcherRule
import com.lilianluca.ledgerly.testing.TestCategories.family
import com.lilianluca.ledgerly.testing.TestCategories.groceries
import com.lilianluca.ledgerly.testing.TestCategories.housing
import com.lilianluca.ledgerly.testing.TestCategories.work
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val archivedHousing = housing.copy(isArchived = true)
    private val repository =
        FakeCategoryRepository(listOf(groceries, archivedHousing, work, family))

    @Test
    fun tabsSplitCategoriesByTypeAndArchivedOnesAreSeparate() = runTest {
        val viewModel = CategoriesViewModel(repository)
        // stateIn(WhileSubscribed) only runs while someone collects, as the screen does.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val expenses = viewModel.uiState.value
        assertFalse(expenses.isLoading)
        assertEquals(listOf(groceries), expenses.active)
        assertEquals(listOf(archivedHousing), expenses.archived)
        assertFalse(expenses.showArchived)

        viewModel.onTypeChange(CategoryType.INCOME)
        viewModel.onShowArchivedChange(true)

        val income = viewModel.uiState.value
        assertEquals(listOf(work, family), income.active)
        assertTrue(income.archived.isEmpty())
        assertTrue(income.showArchived)
    }

    @Test
    fun remove_usedCategoryIsArchivedUnusedIsDeletedAndUndoBringsThemBack() = runTest {
        repository.usage[groceries.id] = 3
        val viewModel = CategoriesViewModel(repository)

        viewModel.removeCategory(groceries.id)
        assertEquals(CategoryRemoval.ARCHIVED, viewModel.recentlyRemoved.value?.removal)
        assertTrue(repository.categories.value.first { it.id == groceries.id }.isArchived)

        viewModel.undoRemove()
        assertFalse(repository.categories.value.first { it.id == groceries.id }.isArchived)

        viewModel.removeCategory(family.id)
        assertEquals(CategoryRemoval.DELETED, viewModel.recentlyRemoved.value?.removal)
        assertTrue(repository.categories.value.none { it.id == family.id })

        viewModel.undoRemove()
        assertEquals(family, repository.categories.value.first { it.id == family.id })
    }
}
