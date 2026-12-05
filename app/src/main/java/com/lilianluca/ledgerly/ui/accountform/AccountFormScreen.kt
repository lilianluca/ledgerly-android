package com.lilianluca.ledgerly.ui.accountform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AccountFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    // Edit mode only; the accounts screen does the delete so it can offer "Undo".
    onDelete: (id: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountFormViewModel = viewModel(factory = AccountFormViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    AccountFormContent(
        uiState = uiState,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onAccountTypeChange = viewModel::onAccountTypeChange,
        onInitialBalanceChange = viewModel::onInitialBalanceChange,
        onToggleInitialBalanceSign = viewModel::onToggleInitialBalanceSign,
        onSave = viewModel::save,
        onDelete = { uiState.editingId?.let(onDelete) },
        modifier = modifier
    )
}
