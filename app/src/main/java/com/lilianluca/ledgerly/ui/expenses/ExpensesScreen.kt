package com.lilianluca.ledgerly.ui.expenses

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Expense
import java.time.LocalDate

@Composable
fun ExpensesScreen(modifier: Modifier = Modifier) {
    var expenses by remember { mutableStateOf<List<Expense>>(emptyList()) }
    var nextId by remember { mutableIntStateOf(1) }

    ExpensesContent(
        expenses = expenses,
        onAddClick = {
            expenses = expenses + Expense(
                id = nextId,
                amount = 159.81,
                description = "Test expense",
                category = Category.entries.random(),
                date = LocalDate.now()
            )
            nextId++
        },
        onDelete = { expense ->
            expenses = expenses - expense
        },
        modifier = modifier
    )
}
