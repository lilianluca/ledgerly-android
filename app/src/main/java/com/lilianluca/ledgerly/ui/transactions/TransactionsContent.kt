package com.lilianluca.ledgerly.ui.transactions

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.AccountCard
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toLongDisplayString
import java.time.LocalDate

@Composable
fun TransactionsContent(
    uiState: TransactionsUiState,
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    val today = LocalDate.now()

    LazyColumn(
        modifier = modifier,
        // No horizontal padding here: the account cards row must scroll to the screen edges,
        // so every other item adds the 16 dp on its own (Modifier.screenPadding()).
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 16.dp)
    ) {
        item {
            OverviewHeader(
                totalBalance = uiState.totalBalance,
                showTotal = uiState.accounts.isNotEmpty(),
                modifier = Modifier.screenPadding()
            )
        }
        // While loading, only the title: no empty state, no zeros that would blink before the data.
        if (uiState.isLoading) return@LazyColumn
        if (uiState.accounts.isNotEmpty()) {
            item {
                LazyRow(
                    modifier = Modifier.padding(top = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.accounts, key = { it.id }) { account ->
                        AccountCard(account = account, modifier = Modifier.width(200.dp))
                    }
                }
            }
        }
        item {
            MonthSummaryCard(
                month = uiState.currentMonth,
                spent = uiState.monthSpent,
                income = uiState.monthIncome,
                spentPercent = uiState.monthSpentPercent,
                modifier = Modifier
                    .screenPadding()
                    .padding(top = 16.dp, bottom = 4.dp)
            )
        }
        if (uiState.transactions.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.transactions_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .screenPadding()
                        .padding(top = 16.dp)
                )
            }
        } else {
            // Each day is a header followed by its own card of transactions.
            uiState.transactionsByDay.forEach { (date, transactions) ->
                item(key = "day-$date") {
                    DayHeader(date = date, today = today, modifier = Modifier.screenPadding())
                }
                itemsIndexed(
                    transactions,
                    key = { _, transaction -> transaction.id }
                ) { index, transaction ->
                    TransactionItem(
                        transaction = transaction,
                        accountName = uiState.accountNames[transaction.accountId],
                        toAccountName = transaction.toAccountId?.let { uiState.accountNames[it] },
                        onClick = { onTransactionClick(transaction.id) },
                        modifier = Modifier
                            .screenPadding()
                            .clip(cardItemShape(index, transactions.lastIndex))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    )
                }
            }
        }
    }
}

private fun Modifier.screenPadding() = padding(horizontal = 16.dp)

// The screen title on the left, the total of all accounts on the right, aligned to the text baseline.
@Composable
private fun OverviewHeader(totalBalance: Long, showTotal: Boolean, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Text(
            text = stringResource(R.string.nav_overview),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        if (showTotal) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.transactions_total),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = totalBalance.toCzk(),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun DayHeader(date: LocalDate, today: LocalDate, modifier: Modifier = Modifier) {
    val text = when (date) {
        today -> stringResource(R.string.transactions_today)
        today.minusDays(1) -> stringResource(R.string.transactions_yesterday)
        else -> date.toLongDisplayString()
    }
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp)
    )
}

// The rows together look like one card: only the first and the last row have rounded corners.
private fun cardItemShape(index: Int, lastIndex: Int): Shape {
    val top = if (index == 0) CardCornerRadius else 0.dp
    val bottom = if (index == lastIndex) CardCornerRadius else 0.dp
    return RoundedCornerShape(
        topStart = top,
        topEnd = top,
        bottomStart = bottom,
        bottomEnd = bottom
    )
}

private val CardCornerRadius = 20.dp

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsContentEmptyPreview() {
    LedgerlyTheme {
        Surface {
            TransactionsContent(
                uiState = TransactionsUiState(),
                onTransactionClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsContentPreview() {
    LedgerlyTheme {
        Surface {
            TransactionsContent(
                uiState = TransactionsUiState(
                    transactions = listOf(
                        Transaction(
                            id = 1,
                            amount = 185813,
                            description = "Food",
                            category = PreviewCategories.groceries,
                            date = LocalDate.now(),
                            type = TransactionType.EXPENSE,
                            accountId = 1
                        ),
                        Transaction(
                            id = 2,
                            amount = 587151,
                            description = "Present",
                            category = PreviewCategories.entertainment,
                            date = LocalDate.now(),
                            type = TransactionType.EXPENSE,
                            accountId = 1
                        ),
                        Transaction(
                            id = 3,
                            amount = 4500000,
                            description = "Salary",
                            category = null,
                            date = LocalDate.now().minusDays(1),
                            type = TransactionType.INCOME,
                            accountId = 2
                        )
                    ),
                    accounts = listOf(
                        Account(id = 1, name = "Cash", type = AccountType.CASH, balance = 125000),
                        Account(
                            id = 2,
                            name = "Air Bank",
                            type = AccountType.CHECKING,
                            balance = 4830050
                        )
                    )
                ),
                onTransactionClick = {}
            )
        }
    }
}
