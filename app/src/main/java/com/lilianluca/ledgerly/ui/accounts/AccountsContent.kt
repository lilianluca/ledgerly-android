package com.lilianluca.ledgerly.ui.accounts

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.ui.AccountCard
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun AccountsContent(
    uiState: AccountsUiState,
    onNavigateToAdd: () -> Unit,
    onAccountClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.accounts_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        // While loading, only the title: no empty state, no zeros that would blink before the data.
        if (uiState.isLoading) return@LazyColumn
        item {
            TotalBalanceCard(
                totalBalance = uiState.totalBalance,
                accountCount = uiState.accounts.size
            )
        }
        if (uiState.accounts.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.accounts_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // A grid of two columns. LazyVerticalGrid cannot be nested in a LazyColumn,
            // so the accounts are split into rows of two.
            items(
                uiState.accounts.chunked(2),
                key = { row -> row.first().id }
            ) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { account ->
                        AccountCard(
                            account = account,
                            modifier = Modifier
                                .weight(1f)
                                // Clipped first, so the ripple has the card's rounded corners.
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onAccountClick(account.id) }
                        )
                    }
                    // Keeps a lone card in the last row at half width.
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            AddAccountButton(onClick = onNavigateToAdd)
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountsContentEmptyPreview() {
    LedgerlyTheme {
        Surface {
            AccountsContent(
                uiState = AccountsUiState(),
                onNavigateToAdd = {},
                onAccountClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountsContentPreview() {
    LedgerlyTheme {
        Surface {
            AccountsContent(
                uiState = AccountsUiState(
                    accounts = listOf(
                        Account(
                            id = 1,
                            name = "Cash",
                            type = AccountType.CASH,
                            balance = 150100
                        ),
                        Account(
                            id = 2,
                            name = "Checking",
                            type = AccountType.CHECKING,
                            balance = 5914818
                        ),
                        Account(
                            id = 3,
                            name = "Savings",
                            type = AccountType.SAVINGS,
                            balance = 17516956
                        )
                    )
                ),
                onNavigateToAdd = {},
                onAccountClick = {}
            )
        }
    }
}
