package com.lilianluca.ledgerly.ui.expenses

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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

private val expenses = listOf(
    Expense(
        id = 1,
        amount = 9259.41,
        description = "TESCO Potraviny",
        category = Category.FOOD,
        date = LocalDate.of(2026, 10, 26)
    ),
    Expense(
        id = 2,
        amount = 7300.0,
        description = "Dárek",
        category = Category.ENTERTAINMENT,
        date = LocalDate.of(2026, 11, 27)
    ),
    Expense(
        id = 3,
        amount = 100.0,
        description = "Trdelník",
        category = Category.ENTERTAINMENT,
        date = LocalDate.of(2026, 11, 27)
    ),
    Expense(
        id = 4,
        amount = 80.81,
        description = "Jízdenka",
        category = Category.TRANSPORT,
        date = LocalDate.of(2026, 11, 28)
    )
)

@Composable
fun ExpensesScreen(modifier: Modifier = Modifier) {
    val sortedExpenses = expenses.sortedByDescending { it.date }

    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ledgerly",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            TotalSpentCard(totalSpent = sortedExpenses.sumOf { it.amount })
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sortedExpenses.forEachIndexed { index, expense ->
                ExpenseRow(expense = expense)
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
private fun ExpensesScreenPreview() {
    LedgerlyTheme {
        Surface {
            ExpensesScreen()
        }
    }
}
