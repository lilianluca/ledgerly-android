package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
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
        modifier = modifier,
        contentPadding = contentPadding
    )
}

// Categories, the six-month chart and the largest expenses come in the next steps.
@Composable
fun StatisticsContent(
    uiState: StatisticsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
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
            Text(
                text = stringResource(R.string.nav_statistics),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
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
                expenseChangePercent = uiState.expenseChangePercent,
                previousMonth = uiState.previousMonth
            )
        }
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
        category = Category.FOOD,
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
                onNextMonth = {}
            )
        }
    }
}
