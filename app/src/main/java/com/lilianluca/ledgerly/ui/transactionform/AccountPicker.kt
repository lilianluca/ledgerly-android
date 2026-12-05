package com.lilianluca.ledgerly.ui.transactionform

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.ui.colors
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.util.toCzk

// A row of small account cards; the selected one gets the account's own color.
// horizontalScroll instead of LazyRow: there are only a few accounts, and a lazy list
// cannot be nested in the form's verticalScroll in the same direction anyway.
@Composable
fun AccountPicker(
    accounts: List<Account>,
    selectedAccountId: Long?,
    onAccountChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        accounts.forEach { account ->
            AccountOption(
                account = account,
                isSelected = account.id == selectedAccountId,
                onClick = { onAccountChange(account.id) }
            )
        }
    }
}

@Composable
private fun AccountOption(account: Account, isSelected: Boolean, onClick: () -> Unit) {
    val colors = account.colors
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) colors.container else colorScheme.surfaceContainerLow,
        contentColor = if (isSelected) colors.content else colorScheme.onSurface,
        modifier = Modifier.width(150.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // The dot keeps the account's color visible even when it is not selected.
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = if (isSelected) colors.content else colors.container,
                            shape = CircleShape
                        )
                )
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = account.balance.toCzk(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountPickerPreview() {
    LedgerlyTheme {
        Surface {
            AccountPicker(
                accounts = listOf(
                    Account(id = 1, name = "Cash", type = AccountType.CASH, balance = 150000),
                    Account(
                        id = 2,
                        name = "Air Bank",
                        type = AccountType.CHECKING,
                        balance = 2500000
                    ),
                    Account(
                        id = 3,
                        name = "Savings",
                        type = AccountType.SAVINGS,
                        balance = 12000000
                    )
                ),
                selectedAccountId = 2,
                onAccountChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
