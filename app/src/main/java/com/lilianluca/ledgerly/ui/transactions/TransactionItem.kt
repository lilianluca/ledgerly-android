package com.lilianluca.ledgerly.ui.transactions

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.label
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.ui.tileStyle
import com.lilianluca.ledgerly.util.toCzk
import java.time.LocalDate

@Composable
fun TransactionItem(
    transaction: Transaction,
    accountName: String?,
    toAccountName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // A refund is money coming in too: plus and green, like income.
    val isIncome = transaction.type == TransactionType.INCOME ||
        transaction.type == TransactionType.REFUND
    val isRefund = transaction.type == TransactionType.REFUND
    val isTransfer = transaction.type == TransactionType.TRANSFER

    // An expense shows its category; an income, transfer or investment without one shows its type.
    val label = transaction.category?.label() ?: stringResource(transaction.type.labelRes)
    // A transfer only moves money between accounts, so it has no sign: the total stays the same.
    val amountText = when (transaction.type) {
        TransactionType.INCOME, TransactionType.REFUND -> "+${transaction.amount.toCzk()}"
        // An investment leaves the account too, so it has a minus like an expense.
        TransactionType.EXPENSE, TransactionType.INVESTMENT -> (-transaction.amount).toCzk()
        TransactionType.TRANSFER -> transaction.amount.toCzk()
    }
    val accounts = if (isTransfer) {
        "${accountName.orEmpty()} → ${toAccountName.orEmpty()}"
    } else {
        accountName
    }
    // The date is not here: the list shows it once above each day.
    val meta = listOfNotNull(label, accounts).joinToString(separator = " · ")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTileBox(style = transaction.tileStyle)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // The chip tells a refund apart from an income: same green plus, but money
                // back for an expense category.
                if (isRefund) RefundChip()
                Text(
                    text = meta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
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
}

@Composable
private fun RefundChip() {
    val green = MaterialTheme.colorScheme.income
    Text(
        text = stringResource(R.string.transaction_type_refund),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.ExtraBold,
        color = green,
        modifier = Modifier
            .background(green.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 1.dp)
    )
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
                    category = PreviewCategories.groceries,
                    date = LocalDate.of(2026, 1, 1),
                    type = TransactionType.EXPENSE,
                    accountId = 1
                ),
                accountName = "Cash",
                toAccountName = null,
                onClick = {}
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
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionItemInvestmentPreview() {
    LedgerlyTheme {
        Surface {
            TransactionItem(
                transaction = Transaction(
                    id = 4,
                    amount = 75000,
                    description = "ETF",
                    category = null,
                    date = LocalDate.of(2026, 12, 7),
                    type = TransactionType.INVESTMENT,
                    accountId = 2
                ),
                accountName = "Air Bank",
                toAccountName = null,
                onClick = {}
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
                onClick = {}
            )
        }
    }
}
