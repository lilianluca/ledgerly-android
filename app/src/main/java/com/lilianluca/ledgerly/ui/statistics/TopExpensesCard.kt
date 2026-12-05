package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.label
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.tileStyle
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toDayMonthString
import java.time.LocalDate

// The month's largest expenses. Unlike the overview list, each row shows its date, because
// the rows are ordered by amount, not grouped by day.
@Composable
fun TopExpensesCard(expenses: List<Transaction>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        if (expenses.isEmpty()) {
            Text(
                text = stringResource(R.string.statistics_no_expenses),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp)
            )
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                expenses.forEach { expense -> TopExpenseRow(expense) }
            }
        }
    }
}

@Composable
private fun TopExpenseRow(expense: Transaction) {
    val category = expense.category?.label().orEmpty()
    Row(
        modifier = Modifier
            .padding(vertical = 9.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTileBox(style = expense.tileStyle)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = expense.description,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$category · ${expense.date.toDayMonthString()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Text(text = (-expense.amount).toCzk(), style = MaterialTheme.typography.titleSmall)
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TopExpensesCardPreview() {
    fun expense(id: Long, description: String, category: Category, amount: Long, day: Int) =
        Transaction(
            id = id,
            amount = amount,
            description = description,
            category = category,
            date = LocalDate.of(2026, 12, day),
            type = TransactionType.EXPENSE,
            accountId = 1
        )
    LedgerlyTheme {
        Surface {
            TopExpensesCard(
                expenses = listOf(
                    expense(1, "Rent", PreviewCategories.housing, 650000, 1),
                    expense(2, "Groceries", PreviewCategories.groceries, 145990, 4),
                    expense(3, "Concert", PreviewCategories.entertainment, 99000, 3),
                    expense(4, "Fuel", PreviewCategories.transport, 82000, 1)
                ),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
