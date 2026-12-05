package com.lilianluca.ledgerly.ui.categoryform

import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.testing.FakeCategoryRepository
import com.lilianluca.ledgerly.testing.MainDispatcherRule
import com.lilianluca.ledgerly.testing.TestCategories.groceries
import com.lilianluca.ledgerly.testing.TestCategories.housing
import com.lilianluca.ledgerly.testing.TestCategories.work
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CategoryFormViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // groceries and housing are defaults (no name, a key); work is the only income category.
    private val repository = FakeCategoryRepository(listOf(groceries, housing, work))

    private fun viewModel(editingId: Long? = null, newType: CategoryType = CategoryType.EXPENSE) =
        CategoryFormViewModel(editingId, newType, repository)

    @Test
    fun new_savesCategoryOfTheTabType() {
        val viewModel = viewModel(newType = CategoryType.INCOME)
        viewModel.onNameChange(" Tutoring ")
        viewModel.onIconChange(CategoryIcon.BOOK)
        viewModel.onColorChange(CategoryColor.TEAL)

        viewModel.save()

        val saved = repository.categories.value.last()
        assertEquals("Tutoring", saved.name)
        assertEquals(CategoryType.INCOME, saved.type)
        assertEquals(CategoryIcon.BOOK, saved.icon)
        assertEquals(CategoryColor.TEAL, saved.color)
        assertTrue(viewModel.uiState.value.isSaved)
    }

    @Test
    fun new_blankNameShowsErrorAndSavesNothing() {
        val viewModel = viewModel()
        viewModel.onNameChange("   ")

        viewModel.save()

        assertEquals(R.string.error_name_empty, viewModel.uiState.value.nameError)
        assertEquals(3, repository.categories.value.size)
    }

    @Test
    fun edit_defaultCategoryKeepsItsTranslatedNameWhenNotRenamed() {
        repository.usage[groceries.id] = 4
        val viewModel = viewModel(editingId = groceries.id)

        val loaded = viewModel.uiState.value
        assertNull(loaded.name)
        assertEquals("GROCERIES", loaded.defaultKey)
        assertEquals(4, loaded.transactionCount)

        viewModel.onColorChange(CategoryColor.GREEN)
        viewModel.save()

        val saved = repository.categories.value.first { it.id == groceries.id }
        assertNull(saved.name)
        assertEquals(CategoryColor.GREEN, saved.color)
    }

    @Test
    fun edit_renamingADefaultStoresTheNewName() {
        val viewModel = viewModel(editingId = housing.id)
        viewModel.onNameChange("Rent")
        viewModel.onEssentialChange(false)

        viewModel.save()

        val saved = repository.categories.value.first { it.id == housing.id }
        assertEquals("Rent", saved.name)
        assertFalse(saved.isEssential)
    }

    @Test
    fun edit_lastActiveCategoryOfItsTypeCannotBeRemoved() {
        assertFalse(viewModel(editingId = work.id).uiState.value.showDelete)
        assertTrue(viewModel(editingId = housing.id).uiState.value.showDelete)
    }

    @Test
    fun edit_archivedCategoryCanBeRestoredOnSave() {
        val archived = housing.copy(isArchived = true)
        repository.categories.value = listOf(groceries, archived, work)
        repository.usage[housing.id] = 2
        val viewModel = viewModel(editingId = housing.id)
        // Used and already archived: there is nothing left for the trash to do.
        assertFalse(viewModel.uiState.value.showDelete)

        viewModel.onRestore()
        viewModel.save()

        assertFalse(repository.categories.value.first { it.id == housing.id }.isArchived)
    }
}
