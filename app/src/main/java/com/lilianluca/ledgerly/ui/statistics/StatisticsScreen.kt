package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.SegmentedOption
import com.lilianluca.ledgerly.ui.SegmentedToggle
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import java.time.YearMonth

@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: StatisticsViewModel = viewModel(factory = StatisticsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatisticsContent(
        uiState = uiState,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onChangesInCrownsChange = viewModel::onChangesInCrownsChange,
        modifier = modifier,
        contentPadding = contentPadding
    )
}

@Composable
fun StatisticsContent(
    uiState: StatisticsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onChangesInCrownsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = modifier,
        // The bottom padding lets the last card scroll above the floating bottom bar.
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.nav_statistics),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                // The saved unit is not known yet either, so the toggle waits too.
                if (!uiState.isLoading) {
                    ChangeUnitToggle(
                        inCrowns = uiState.changesInCrowns,
                        onChange = onChangesInCrownsChange
                    )
                }
            }
        }
        // While loading, only the title: no empty state, no zeros that would blink before the data.
        if (uiState.isLoading) return@LazyColumn

        item {
            MonthSwitcher(
                month = uiState.selectedMonth,
                canGoToPrevious = uiState.canGoToPrevious,
                canGoToNext = uiState.canGoToNext,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth
            )
        }
        item {
            StatisticsSummaryCard(
                expenses = uiState.expenses,
                income = uiState.income,
                remaining = uiState.remaining,
                expenseChange = uiState.expenseChange,
                expenseChangePercent = uiState.expenseChangePercent,
                changesInCrowns = uiState.changesInCrowns,
                previousMonth = uiState.previousMonth
            )
        }
        item { SectionTitle(stringResource(R.string.statistics_savings_title)) }
        item {
            SavingsCard(
                income = uiState.income,
                invested = uiState.invested,
                essential = uiState.essentialExpenses,
                discretionary = uiState.discretionaryExpenses,
                savingsRatePercent = uiState.savingsRatePercent
            )
        }
        item { SectionTitle(stringResource(R.string.statistics_by_category)) }
        item {
            CategoryBreakdownCard(
                categories = uiState.categories,
                largestAmount = uiState.largestCategoryAmount,
                changesInCrowns = uiState.changesInCrowns,
                previousMonth = uiState.previousMonth
            )
        }
        item { SectionTitle(stringResource(R.string.statistics_last_six_months)) }
        item { SixMonthChartCard(months = uiState.lastSixMonths) }
        item { SectionTitle(stringResource(R.string.statistics_top_expenses)) }
        item { TopExpensesCard(expenses = uiState.topExpenses) }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StatisticsContentPreview() {
    val december = YearMonth.of(2026, 12)
    fun expense(id: Long, amount: Long, month: YearMonth) = Transaction(
        id = id,
        amount = amount,
        description = "Groceries",
        category = PreviewCategories.groceries,
        date = month.atDay(5),
        type = TransactionType.EXPENSE,
        accountId = 1
    )
    LedgerlyTheme {
        Surface {
            StatisticsContent(
                uiState = StatisticsUiState(
                    transactions = listOf(
                        expense(1, 1537190, december),
                        expense(2, 1370000, december.minusMonths(1)),
                        Transaction(
                            id = 3,
                            amount = 4500000,
                            description = "Salary",
                            category = null,
                            date = december.atDay(1),
                            type = TransactionType.INCOME,
                            accountId = 1
                        )
                    ),
                    selectedMonth = december,
                    currentMonth = december
                ),
                onPreviousMonth = {},
                onNextMonth = {},
                onChangesInCrownsChange = {}
            )
        }
    }
}

// % | Kč: how all changes against the previous month on this screen are shown.
@Composable
private fun ChangeUnitToggle(inCrowns: Boolean, onChange: (Boolean) -> Unit) {
    SegmentedToggle(
        options = listOf(
            SegmentedOption("%", stringResource(R.string.statistics_changes_in_percent)),
            SegmentedOption(
                stringResource(R.string.currency_czk),
                stringResource(R.string.statistics_changes_in_crowns)
            )
        ),
        selectedIndex = if (inCrowns) 1 else 0,
        onSelect = { index -> onChange(index == 1) },
        modifier = Modifier.height(40.dp),
        textStyle = MaterialTheme.typography.titleSmall
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 8.dp)
    )
}
