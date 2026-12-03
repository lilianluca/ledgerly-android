package com.lilianluca.ledgerly.ui.addexpense

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun AddExpenseContent(
    uiState: AddExpenseUiState,
    onBack: () -> Unit,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (Category) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.add_expense_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Button(onClick = onBack) {
            Text(text = stringResource(R.string.action_back))
        }
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChange,
            label = { Text(stringResource(R.string.add_expense_amount)) },
            singleLine = true,
            isError = uiState.amountError != null,
            supportingText = uiState.amountError?.let { error -> { Text(stringResource(error)) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            label = { Text(stringResource(R.string.add_expense_description)) },
            singleLine = true,
            isError = uiState.descriptionError != null,
            supportingText = uiState.descriptionError?.let { error ->
                { Text(stringResource(error)) }
            },
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.entries.forEach { category ->
                FilterChip(
                    selected = category == uiState.category,
                    onClick = { onCategoryChange(category) },
                    label = { Text(stringResource(category.labelRes)) }
                )
            }
        }
        Button(onClick = onSave, enabled = !uiState.isSaving) {
            Text(text = stringResource(R.string.action_save))
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddExpenseContentPreview() {
    LedgerlyTheme {
        Surface {
            AddExpenseContent(
                uiState = AddExpenseUiState(
                    amount = "abc",
                    amountError = R.string.error_amount_invalid,
                    descriptionError = R.string.error_description_empty
                ),
                onBack = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onSave = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddExpenseContentEmptyPreview() {
    LedgerlyTheme {
        Surface {
            AddExpenseContent(
                uiState = AddExpenseUiState(),
                onBack = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onSave = {}
            )
        }
    }
}
