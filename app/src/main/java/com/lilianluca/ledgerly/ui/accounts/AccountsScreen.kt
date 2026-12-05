package com.lilianluca.ledgerly.ui.accounts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AccountsScreen(
    onNavigateToAdd: () -> Unit,
    onAccountClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: AccountsViewModel = viewModel(factory = AccountsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AccountsContent(
        uiState = uiState,
        onNavigateToAdd = onNavigateToAdd,
        onAccountClick = onAccountClick,
        modifier = modifier,
        contentPadding = contentPadding
    )
}
