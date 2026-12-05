package com.lilianluca.ledgerly.ui.transactions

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
fun TransactionsScreen(
    onTransactionClick: (Long) -> Unit,
    // Id of a transaction the edit form asked to delete, or null.
    deleteRequest: Long?,
    onDeleteRequestHandled: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onLoaded: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: TransactionsViewModel = viewModel(factory = TransactionsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentlyDeleted by viewModel.recentlyDeleted.collectAsStateWithLifecycle()

    // Runs again whenever isLoading changes; only the change to false reports.
    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) onLoaded()
    }

    LaunchedEffect(deleteRequest) {
        if (deleteRequest != null) {
            viewModel.deleteTransaction(deleteRequest)
            // Cleared at once, so the same request is not handled again (e.g. after rotation).
            onDeleteRequestHandled()
        }
    }

    val message = stringResource(R.string.transaction_deleted)
    val undo = stringResource(R.string.action_undo)
    LaunchedEffect(recentlyDeleted) {
        if (recentlyDeleted != null) {
            // showSnackbar suspends until the snackbar is gone and says how it ended.
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undo,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            } else {
                viewModel.clearRecentlyDeleted()
            }
        }
    }

    TransactionsContent(
        uiState = uiState,
        onTransactionClick = onTransactionClick,
        modifier = modifier,
        contentPadding = contentPadding
    )
}
