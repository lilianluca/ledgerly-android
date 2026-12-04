package com.lilianluca.ledgerly.ui.accounts

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun AccountsContent(
    uiState: AccountsUiState,
    onBack: () -> Unit,
    onNavigateToAdd: () -> Unit,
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
                    text = stringResource(R.string.accounts_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TotalBalanceCard(totalBalance = uiState.totalBalance)
                Button(onClick = onNavigateToAdd) {
                    Text(
                        text = stringResource(R.string.accounts_add)
                    )
                }
            }
        }
        if (uiState.accounts.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.accounts_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            itemsIndexed(
                uiState.accounts,
                key = { _, account -> account.id }
            ) { index, account ->
                AccountItem(account = account)
                if (index < uiState.accounts.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
        item {
            Button(onClick = onBack) {
                Text(text = stringResource(R.string.action_back))
            }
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
                onBack = {},
                onNavigateToAdd = {}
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
                onBack = {},
                onNavigateToAdd = {}
            )
        }
    }
}
