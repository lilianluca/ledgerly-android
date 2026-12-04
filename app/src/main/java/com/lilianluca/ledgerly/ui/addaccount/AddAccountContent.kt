package com.lilianluca.ledgerly.ui.addaccount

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.MAX_ACCOUNT_NAME_LENGTH
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun AddAccountContent(
    uiState: AddAccountUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onAccountTypeChange: (AccountType) -> Unit,
    onInitialBalanceChange: (String) -> Unit,
    onToggleInitialBalanceSign: () -> Unit,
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
            text = stringResource(R.string.add_account_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Button(onClick = onBack) {
            Text(
                text = stringResource(R.string.action_back)
            )
        }
        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.add_account_name)) },
            singleLine = true,
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { error ->
                { Text(stringResource(error, MAX_ACCOUNT_NAME_LENGTH)) }
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccountType.entries.forEach { accountType ->
                FilterChip(
                    selected = accountType == uiState.type,
                    onClick = { onAccountTypeChange(accountType) },
                    label = { Text(stringResource(accountType.labelRes)) }
                )
            }
        }
        OutlinedTextField(
            value = uiState.initialBalance,
            onValueChange = onInitialBalanceChange,
            label = { Text(stringResource(R.string.add_account_initial_balance)) },
            singleLine = true,
            isError = uiState.initialBalanceError != null,
            supportingText = {
                Text(
                    if (uiState.initialBalanceError != null) {
                        stringResource(uiState.initialBalanceError)
                    } else {
                        stringResource(R.string.add_account_initial_balance_hint)
                    }
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            trailingIcon = {
                TextButton(onClick = onToggleInitialBalanceSign) {
                    Text("±")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onSave, enabled = !uiState.isSaving) {
            Text(
                text = stringResource(R.string.action_save)
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddAccountNameTooLongPreview() {
    LedgerlyTheme {
        Surface {
            AddAccountContent(
                uiState = AddAccountUiState(
                    name = "Some account name - Name too long",
                    nameError = R.string.error_name_too_long,
                    initialBalanceError = R.string.error_amount_invalid
                ),
                onBack = {},
                onNameChange = {},
                onAccountTypeChange = {},
                onInitialBalanceChange = {},
                onToggleInitialBalanceSign = {},
                onSave = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddAccountEmptyPreview() {
    LedgerlyTheme {
        Surface {
            AddAccountContent(
                uiState = AddAccountUiState(),
                onBack = {},
                onNameChange = {},
                onAccountTypeChange = {},
                onInitialBalanceChange = {},
                onToggleInitialBalanceSign = {},
                onSave = {}
            )
        }
    }
}
