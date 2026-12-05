package com.lilianluca.ledgerly.ui.categoryform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CategoryFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    // Edit mode only; the categories screen does the delete so it can offer "Undo".
    onDelete: (id: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryFormViewModel = viewModel(factory = CategoryFormViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    CategoryFormContent(
        uiState = uiState,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onIconChange = viewModel::onIconChange,
        onColorChange = viewModel::onColorChange,
        onEssentialChange = viewModel::onEssentialChange,
        onRestore = viewModel::onRestore,
        onSave = viewModel::save,
        onDelete = { uiState.editingId?.let(onDelete) },
        modifier = modifier
    )
}
