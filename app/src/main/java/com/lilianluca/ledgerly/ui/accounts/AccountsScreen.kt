package com.lilianluca.ledgerly.ui.accounts

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilianluca.ledgerly.R

@Composable
fun AccountsScreen(
    onNavigateToAdd: () -> Unit,
    onAccountClick: (Long) -> Unit,
    // Id of an account the edit form asked to delete, or null.
    removeRequest: Long?,
    onRemoveRequestHandled: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: AccountsViewModel = viewModel(factory = AccountsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentlyRemoved by viewModel.recentlyRemoved.collectAsStateWithLifecycle()

    // The same flow as deleting a transaction in TransactionsScreen.
    LaunchedEffect(removeRequest) {
        if (removeRequest != null) {
            viewModel.removeAccount(removeRequest)
            onRemoveRequestHandled()
        }
    }

    val message = stringResource(R.string.account_deleted)
    val undo = stringResource(R.string.action_undo)
    LaunchedEffect(recentlyRemoved) {
        if (recentlyRemoved != null) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undo,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoRemove()
            } else {
                viewModel.clearRecentlyRemoved()
            }
        }
    }

    AccountsContent(
        uiState = uiState,
        onNavigateToAdd = onNavigateToAdd,
        onAccountClick = onAccountClick,
        modifier = modifier,
        contentPadding = contentPadding
    )
}
