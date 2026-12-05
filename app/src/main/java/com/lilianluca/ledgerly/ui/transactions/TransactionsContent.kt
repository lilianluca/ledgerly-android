package com.lilianluca.ledgerly.ui.transactions

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import java.time.LocalDate

@Composable
fun TransactionsContent(
    uiState: TransactionsUiState,
    onNavigateToAdd: () -> Unit,
    onNavigateToAccounts: () -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TotalSpentCard(totalSpent = uiState.totalSpent)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onNavigateToAdd) {
                        Text(text = stringResource(R.string.transactions_add))
                    }
                    Button(onClick = onNavigateToAccounts) {
                        Text(text = stringResource(R.string.transactions_accounts))
                    }
                }
            }
        }
        if (uiState.transactions.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.transactions_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            itemsIndexed(
                uiState.transactions,
                key = { _, transaction -> transaction.id }
            ) { index, transaction ->
                TransactionItem(
                    transaction = transaction,
                    accountName = uiState.accountNames[transaction.accountId],
                    toAccountName = transaction.toAccountId?.let { uiState.accountNames[it] },
                    onDelete = { onDelete(transaction.id) }
                )
                if (index < uiState.transactions.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionsContentEmptyPreview() {
    LedgerlyTheme {
        Surface {
            TransactionsContent(
                uiState = TransactionsUiState(),
                onNavigateToAdd = {},
                onNavigateToAccounts = {},
                onDelete = {}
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
                            category = Category.FOOD,
                            date = LocalDate.of(2026, 12, 2),
                            type = TransactionType.EXPENSE,
                            accountId = 1
                        ),
                        Transaction(
                            id = 2,
                            amount = 587151,
                            description = "Present",
                            category = Category.ENTERTAINMENT,
                            date = LocalDate.of(2026, 12, 3),
                            type = TransactionType.EXPENSE,
                            accountId = 1
                        ),
                        Transaction(
                            id = 3,
                            amount = 4500000,
                            description = "Salary",
                            category = null,
                            date = LocalDate.of(2026, 12, 1),
                            type = TransactionType.INCOME,
                            accountId = 2
                        )
                    ),
                    accountNames = mapOf(1L to "Cash", 2L to "Air Bank")
                ),
                onNavigateToAdd = {},
                onNavigateToAccounts = {},
                onDelete = {}
            )
        }
    }
}
