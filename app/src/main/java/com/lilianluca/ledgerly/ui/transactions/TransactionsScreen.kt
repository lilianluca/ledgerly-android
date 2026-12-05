package com.lilianluca.ledgerly.ui.transactions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TransactionsScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToAccounts: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsViewModel = viewModel(factory = TransactionsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TransactionsContent(
        uiState = uiState,
        onNavigateToAdd = onNavigateToAdd,
        onNavigateToAccounts = onNavigateToAccounts,
        onDelete = viewModel::deleteTransaction,
        modifier = modifier
    )
}
