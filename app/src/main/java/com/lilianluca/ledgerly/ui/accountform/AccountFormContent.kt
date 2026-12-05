package com.lilianluca.ledgerly.ui.accountform

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.MAX_ACCOUNT_NAME_LENGTH
import com.lilianluca.ledgerly.ui.AccountCard
import com.lilianluca.ledgerly.ui.AccountColors
import com.lilianluca.ledgerly.ui.FieldError
import com.lilianluca.ledgerly.ui.FormDeleteButton
import com.lilianluca.ledgerly.ui.FormHeader
import com.lilianluca.ledgerly.ui.FormTextField
import com.lilianluca.ledgerly.ui.SectionLabel
import com.lilianluca.ledgerly.ui.SelectableTile
import com.lilianluca.ledgerly.ui.colors
import com.lilianluca.ledgerly.ui.iconTile
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.util.toCentsOrNull

@Composable
fun AccountFormContent(
    uiState: AccountFormUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onAccountTypeChange: (AccountType) -> Unit,
    onInitialBalanceChange: (String) -> Unit,
    onToggleInitialBalanceSign: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // The sign lives in the text ("-1500"), as before; the UI only shows it as the +/- toggle.
    val isNegative = uiState.initialBalance.startsWith("-")

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FormHeader(
            title = if (uiState.isEditing) {
                stringResource(R.string.edit_account_title)
            } else {
                stringResource(R.string.add_account_title)
            },
            onBack = onBack,
            action = if (uiState.isEditing) {
                { FormDeleteButton(onClick = onDelete, enabled = !uiState.isSaving) }
            } else {
                null
            }
        )
        AccountPreview(uiState = uiState, modifier = Modifier.padding(top = 8.dp))

        SectionLabel(text = stringResource(R.string.account_form_name))
        FormTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = stringResource(R.string.account_form_name),
            isError = uiState.nameError != null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )
        FieldError(uiState.nameError, Modifier, MAX_ACCOUNT_NAME_LENGTH)

        SectionLabel(text = stringResource(R.string.account_form_type))
        AccountTypePicker(selected = uiState.type, onTypeChange = onAccountTypeChange)

        SectionLabel(text = stringResource(R.string.account_form_initial_balance))
        // IntrinsicSize.Min: the row is as tall as the field, so the toggle can fill that height.
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SignToggle(
                isNegative = isNegative,
                onToggle = onToggleInitialBalanceSign,
                modifier = Modifier.fillMaxHeight()
            )
            FormTextField(
                // The field shows the number only; the minus is the toggle's job.
                value = uiState.initialBalance.removePrefix("-"),
                onValueChange = { text ->
                    onInitialBalanceChange(if (isNegative) "-$text" else text)
                },
                label = stringResource(R.string.account_form_initial_balance),
                placeholder = "0",
                isError = uiState.initialBalanceError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailing = {
                    Text(
                        text = stringResource(R.string.currency_czk),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
        if (uiState.initialBalanceError != null) {
            FieldError(error = uiState.initialBalanceError)
        } else {
            Text(
                text = stringResource(R.string.account_form_initial_balance_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier
                .padding(top = 16.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = stringResource(R.string.action_save),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

// The account as it will look in the list. A new account has no id yet and the color comes
// from the id, so its preview uses the neutral primary color instead of guessing; an edited
// account already has its own color.
@Composable
private fun AccountPreview(uiState: AccountFormUiState, modifier: Modifier = Modifier) {
    val account = Account(
        id = uiState.editingId ?: 0,
        name = uiState.name.ifBlank { stringResource(R.string.account_form_preview_name) },
        type = uiState.type,
        balance = (uiState.initialBalance.toCentsOrNull() ?: 0) + uiState.transactionsTotal
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AccountCard(
            account = account,
            colors = if (uiState.isEditing) {
                account.colors
            } else {
                AccountColors(
                    container = MaterialTheme.colorScheme.primary,
                    content = MaterialTheme.colorScheme.onPrimary
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (!uiState.isEditing) {
            Text(
                text = stringResource(R.string.account_form_preview_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AccountTypePicker(
    selected: AccountType,
    onTypeChange: (AccountType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AccountType.entries.forEach { type ->
            SelectableTile(
                tile = type.iconTile,
                label = stringResource(type.labelRes),
                isSelected = type == selected,
                onClick = { onTypeChange(type) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// Two segments, + and -. The ViewModel only knows "toggle", so a tap on the segment
// that is already selected does nothing.
@Composable
private fun SignToggle(isNegative: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .background(colorScheme.surfaceContainerHigh, RoundedCornerShape(16.dp))
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(
            Triple(false, "+", R.string.account_form_sign_positive),
            Triple(true, "−", R.string.account_form_sign_negative)
        ).forEach { (negative, symbol, description) ->
            val isSelected = negative == isNegative
            val descriptionText = stringResource(description)
            Surface(
                selected = isSelected,
                onClick = { if (!isSelected) onToggle() },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colorScheme.surfaceContainerLow else Color.Transparent,
                contentColor = if (isSelected) {
                    colorScheme.onSurface
                } else {
                    colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .semantics { contentDescription = descriptionText }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = symbol, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountFormNameTooLongPreview() {
    LedgerlyTheme {
        Surface {
            AccountFormContent(
                uiState = AccountFormUiState(
                    name = "Some account name - Name too long",
                    nameError = R.string.error_name_too_long,
                    initialBalanceError = R.string.error_amount_invalid
                ),
                onBack = {},
                onNameChange = {},
                onAccountTypeChange = {},
                onInitialBalanceChange = {},
                onToggleInitialBalanceSign = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountFormEmptyPreview() {
    LedgerlyTheme {
        Surface {
            AccountFormContent(
                uiState = AccountFormUiState(),
                onBack = {},
                onNameChange = {},
                onAccountTypeChange = {},
                onInitialBalanceChange = {},
                onToggleInitialBalanceSign = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountFormEditPreview() {
    LedgerlyTheme {
        Surface {
            AccountFormContent(
                uiState = AccountFormUiState(
                    // Edit mode: different title, the account's own color, no color hint.
                    editingId = 2,
                    name = "Savings",
                    type = AccountType.SAVINGS,
                    initialBalance = "15000",
                    transactionsTotal = 250000
                ),
                onBack = {},
                onNameChange = {},
                onAccountTypeChange = {},
                onInitialBalanceChange = {},
                onToggleInitialBalanceSign = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}
