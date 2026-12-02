package com.lilianluca.ledgerly.ui.expenses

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Expense
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import java.time.LocalDate

@Composable
fun ExpensesContent(
    expenses: List<Expense>,
    onAddClick: () -> Unit,
    onDelete: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val sortedExpenses =
        expenses.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })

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
                    text = "Ledgerly",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TotalSpentCard(totalSpent = sortedExpenses.sumOf { it.amount })
                Button(onClick = onAddClick) {
                    Text(text = "Add test expense")
                }
            }
        }
        if (sortedExpenses.isEmpty()) {
            item {
                Text(
                    text = "No expenses yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            itemsIndexed(sortedExpenses, key = { _, expense -> expense.id }) { index, expense ->
                ExpenseItem(expense = expense, onDelete = { onDelete(expense) })
                if (index < sortedExpenses.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExpensesContentEmptyPreview() {
    LedgerlyTheme {
        Surface {
            ExpensesContent(
                expenses = emptyList(),
                onAddClick = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExpensesContentPreview() {
    LedgerlyTheme {
        Surface {
            ExpensesContent(
                expenses = listOf(
                    Expense(
                        id = 1,
                        amount = 1858.13,
                        description = "Food",
                        category = Category.FOOD,
                        date = LocalDate.of(2026, 12, 2)
                    ),
                    Expense(
                        id = 2,
                        amount = 5871.51,
                        description = "Present",
                        category = Category.ENTERTAINMENT,
                        date = LocalDate.of(2026, 12, 3)
                    )
                ),
                onAddClick = {},
                onDelete = {}
            )
        }
    }
}
