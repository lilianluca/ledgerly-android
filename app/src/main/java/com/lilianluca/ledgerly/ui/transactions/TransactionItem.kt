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
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toDisplayString
import java.time.LocalDate

@Composable
fun TransactionItem(transaction: Transaction, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .padding(vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = stringResource(
                        R.string.transaction_meta,
                        stringResource(transaction.category.labelRes),
                        transaction.date.toDisplayString()
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = transaction.amount.toCzk(),
                style = MaterialTheme.typography.titleMedium
            )
        }
        AnimatedVisibility(visible = isExpanded) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(text = stringResource(R.string.action_delete))
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionItemPreview() {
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
                onDelete = {}
            )
        }
    }
}
