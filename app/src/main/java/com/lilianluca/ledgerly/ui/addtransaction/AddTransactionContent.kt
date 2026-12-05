package com.lilianluca.ledgerly.ui.addtransaction

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun AddTransactionContent(
    uiState: AddTransactionUiState,
    onBack: () -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (Category) -> Unit,
    onAccountChange: (Long) -> Unit,
    onToAccountChange: (Long) -> Unit,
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
        FormHeader(onBack = onBack)
        TransactionTypeChips(
            selected = uiState.type,
            onTypeChange = onTypeChange,
            modifier = Modifier.fillMaxWidth()
        )
        AmountCard(
            type = uiState.type,
            amount = uiState.amount,
            onAmountChange = onAmountChange,
            description = uiState.description,
            onDescriptionChange = onDescriptionChange,
            modifier = Modifier.padding(top = 8.dp)
        )
        // White text on the colored card cannot show errors well, so they go under it.
        listOfNotNull(uiState.amountError, uiState.descriptionError).forEach { error ->
            Text(
                text = stringResource(error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        val isTransfer = uiState.type == TransactionType.TRANSFER
        val accountLabel = if (isTransfer) {
            R.string.add_transaction_from_account
        } else {
            R.string.add_transaction_account
        }
        AccountDropdown(
            label = stringResource(accountLabel),
            accounts = uiState.accounts,
            selectedAccountId = uiState.selectedAccountId,
            error = uiState.accountError,
            onAccountChange = onAccountChange,
            modifier = Modifier.fillMaxWidth()
        )
        if (isTransfer) {
            AccountDropdown(
                label = stringResource(R.string.add_transaction_to_account),
                accounts = uiState.accounts,
                selectedAccountId = uiState.selectedToAccountId,
                error = uiState.toAccountError,
                onAccountChange = onToAccountChange,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (uiState.type == TransactionType.EXPENSE) {
            Text(
                text = stringResource(R.string.add_transaction_category),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
        }
        Button(onClick = onSave, enabled = !uiState.isSaving) {
            Text(text = stringResource(R.string.action_save))
        }
    }
}

@Composable
private fun FormHeader(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.action_back)
            )
        }
        Text(
            text = stringResource(R.string.add_transaction_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        // Same width as the back button, so the title is centered on the screen.
        Spacer(modifier = Modifier.size(48.dp))
    }
}

@Composable
private fun TransactionTypeChips(
    selected: TransactionType,
    onTypeChange: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    // selectableGroup tells TalkBack these belong together and only one can be selected.
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TransactionType.entries.forEach { type ->
            val isSelected = type == selected
            val colorScheme = MaterialTheme.colorScheme
            // This Surface overload is selectable: it has selected + onClick.
            Surface(
                selected = isSelected,
                onClick = { onTypeChange(type) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) type.formColor else colorScheme.surfaceContainerHigh,
                contentColor = if (isSelected) OnFormColor else colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(type.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountDropdown(
    label: String,
    accounts: List<Account>,
    selectedAccountId: Long?,
    @StringRes error: Int?,
    onAccountChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = accounts.find { it.id == selectedAccountId }?.name.orEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = error != null,
            supportingText = error?.let { { Text(stringResource(it)) } },
            singleLine = true,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            accounts.forEach { account ->
                DropdownMenuItem(
                    text = { Text(account.name) },
                    onClick = {
                        onAccountChange(account.id)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

private val previewAccounts = listOf(
    Account(id = 1, name = "Cash", type = AccountType.CASH, balance = 150000),
    Account(id = 2, name = "Air Bank", type = AccountType.CHECKING, balance = 2500000)
)

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddTransactionContentPreview() {
    LedgerlyTheme {
        Surface {
            AddTransactionContent(
                uiState = AddTransactionUiState(
                    accounts = previewAccounts,
                    selectedAccountId = 2
                ),
                onBack = {},
                onTypeChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onSave = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddTransactionContentErrorsPreview() {
    LedgerlyTheme {
        Surface {
            AddTransactionContent(
                uiState = AddTransactionUiState(
                    amount = "abc",
                    accounts = previewAccounts,
                    amountError = R.string.error_amount_invalid,
                    descriptionError = R.string.error_description_empty,
                    accountError = R.string.error_account_required
                ),
                onBack = {},
                onTypeChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onSave = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddTransactionContentIncomePreview() {
    LedgerlyTheme {
        Surface {
            AddTransactionContent(
                uiState = AddTransactionUiState(
                    type = TransactionType.INCOME,
                    amount = "45000",
                    description = "Salary",
                    accounts = previewAccounts,
                    selectedAccountId = 2
                ),
                onBack = {},
                onTypeChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onSave = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddTransactionContentTransferPreview() {
    LedgerlyTheme {
        Surface {
            AddTransactionContent(
                uiState = AddTransactionUiState(
                    type = TransactionType.TRANSFER,
                    amount = "2000",
                    description = "ATM withdrawal",
                    accounts = previewAccounts,
                    selectedAccountId = 2,
                    selectedToAccountId = 1
                ),
                onBack = {},
                onTypeChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onSave = {}
            )
        }
    }
}
