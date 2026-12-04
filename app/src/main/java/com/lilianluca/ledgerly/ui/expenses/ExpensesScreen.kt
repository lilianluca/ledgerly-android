package com.lilianluca.ledgerly.ui.expenses

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ExpensesScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToAccounts: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExpensesContent(
        uiState = uiState,
        onNavigateToAdd = onNavigateToAdd,
        onNavigateToAccounts = onNavigateToAccounts,
        onDelete = viewModel::deleteExpense,
        modifier = modifier
    )
}
