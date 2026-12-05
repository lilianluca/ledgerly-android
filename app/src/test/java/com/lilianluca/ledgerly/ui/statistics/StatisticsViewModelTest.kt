package com.lilianluca.ledgerly.ui.statistics

import androidx.lifecycle.SavedStateHandle
import com.lilianluca.ledgerly.testing.FakeTransactionRepository
import com.lilianluca.ledgerly.testing.FakeUserPreferencesRepository
import com.lilianluca.ledgerly.testing.MainDispatcherRule
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StatisticsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakeUserPreferencesRepository()
    private val savedState = SavedStateHandle()

    // Lazy: created inside the test, after the rule has replaced Dispatchers.Main. A plain
    // property would be created with the test class, before the rule runs.
    private val viewModel by lazy {
        StatisticsViewModel(FakeTransactionRepository(), preferences, savedState)
    }

    // uiState is shared only while someone collects it (WhileSubscribed), as the screen does.
    // The unconfined dispatcher starts the collector at once instead of on the next tick.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun TestScope.collectUiState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun loadingUntilFirstData() = runTest {
        assertTrue(viewModel.uiState.value.isLoading)

        collectUiState()

        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun monthSwitching_neverGoesPastCurrentMonth() = runTest {
        collectUiState()
        val now = YearMonth.now()

        viewModel.onNextMonth()
        assertEquals(now, viewModel.uiState.value.selectedMonth)

        viewModel.onPreviousMonth()
        viewModel.onPreviousMonth()
        assertEquals(now.minusMonths(2), viewModel.uiState.value.selectedMonth)
        // Kept in the SavedStateHandle, so it survives the process being killed.
        assertEquals(now.minusMonths(2).toString(), savedState.get<String>("selected_month"))
    }

    @Test
    fun changeUnit_isSavedInPreferences() = runTest {
        collectUiState()

        viewModel.onChangesInCrownsChange(true)

        assertTrue(preferences.changesInCrowns.value)
        assertTrue(viewModel.uiState.value.changesInCrowns)
    }
}
