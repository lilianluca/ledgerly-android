package com.lilianluca.ledgerly.ui.transactions

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.iconTile
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toDisplayString
import java.time.LocalDate

@Composable
fun TransactionItem(
    transaction: Transaction,
    accountName: String?,
    toAccountName: String?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val isIncome = transaction.type == TransactionType.INCOME
    val isTransfer = transaction.type == TransactionType.TRANSFER

    // An expense shows its category; an income has none, so it shows its type instead.
    val label = transaction.category?.labelRes ?: transaction.type.labelRes
    // A transfer only moves money between accounts, so it has no sign: the total stays the same.
    val amountText = when (transaction.type) {
        TransactionType.INCOME -> "+${transaction.amount.toCzk()}"
        TransactionType.EXPENSE -> (-transaction.amount).toCzk()
        TransactionType.TRANSFER -> transaction.amount.toCzk()
    }
    val accounts = if (isTransfer) {
        "${accountName.orEmpty()} → ${toAccountName.orEmpty()}"
    } else {
        accountName
    }
    val meta = listOfNotNull(
        stringResource(label),
        accounts,
        transaction.date.toDisplayString()
    ).joinToString(separator = " · ")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTileBox(tile = transaction.iconTile)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = meta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = amountText,
                color = if (isIncome) {
                    MaterialTheme.colorScheme.income
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.titleMedium
            )
        }
        AnimatedVisibility(visible = isExpanded) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.padding(start = 52.dp, top = 8.dp)
            ) {
                Text(text = stringResource(R.string.action_delete))
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionItemExpensePreview() {
    val longDescription =
        "Food - this is a very long description - it should show three dots"
    LedgerlyTheme {
        Surface {
            TransactionItem(
                transaction = Transaction(
                    id = 1,
                    amount = 225999,
                    description = longDescription,
                    category = Category.FOOD,
                    date = LocalDate.of(2026, 1, 1),
                    type = TransactionType.EXPENSE,
                    accountId = 1
                ),
                accountName = "Cash",
                toAccountName = null,
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionItemIncomePreview() {
    LedgerlyTheme {
        Surface {
            TransactionItem(
                transaction = Transaction(
                    id = 2,
                    amount = 4500000,
                    description = "Salary",
                    category = null,
                    date = LocalDate.of(2026, 12, 1),
                    type = TransactionType.INCOME,
                    accountId = 2
                ),
                accountName = "Air Bank",
                toAccountName = null,
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionItemTransferPreview() {
    LedgerlyTheme {
        Surface {
            TransactionItem(
                transaction = Transaction(
                    id = 3,
                    amount = 200000,
                    description = "ATM withdrawal",
                    category = null,
                    date = LocalDate.of(2026, 12, 4),
                    type = TransactionType.TRANSFER,
                    accountId = 2,
                    toAccountId = 1
                ),
                accountName = "Air Bank",
                toAccountName = "Cash",
                onDelete = {}
            )
        }
    }
}
