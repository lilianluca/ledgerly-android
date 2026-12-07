package com.lilianluca.ledgerly.ui.transactionform

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.FieldError
import com.lilianluca.ledgerly.ui.FormDeleteButton
import com.lilianluca.ledgerly.ui.FormHeader
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.SectionLabel
import com.lilianluca.ledgerly.ui.SwitchCard
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import java.time.LocalDate

@Composable
fun TransactionFormContent(
    uiState: TransactionFormUiState,
    onBack: () -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onRefundChange: (Boolean) -> Unit,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onAccountChange: (Long) -> Unit,
    onToAccountChange: (Long) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FormHeader(
            title = if (uiState.isEditing) {
                stringResource(R.string.edit_transaction_title)
            } else {
                stringResource(R.string.add_transaction_title)
            },
            onBack = onBack,
            action = if (uiState.isEditing) {
                { FormDeleteButton(onClick = onDelete, enabled = !uiState.isSaving) }
            } else {
                null
            }
        )
        // Until the values are loaded, only the header (with Back) is shown.
        if (uiState.isLoading) return@Column
        TransactionTypeChips(
            selected = uiState.type,
            onTypeChange = onTypeChange,
            modifier = Modifier.fillMaxWidth()
        )
        AmountCard(
            type = uiState.savedType,
            amount = uiState.amount,
            onAmountChange = onAmountChange,
            description = uiState.description,
            onDescriptionChange = onDescriptionChange,
            modifier = Modifier.padding(top = 8.dp)
        )
        // White text on the colored card cannot show errors well, so they go under it.
        FieldError(error = uiState.amountError)
        FieldError(error = uiState.descriptionError)
        if (uiState.type == TransactionType.EXPENSE) {
            SwitchCard(
                title = stringResource(R.string.transaction_form_refund),
                hint = stringResource(R.string.transaction_form_refund_hint),
                checked = uiState.isRefund,
                onCheckedChange = onRefundChange,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        val isTransfer = uiState.type == TransactionType.TRANSFER
        val isInvestment = uiState.type == TransactionType.INVESTMENT
        val accountLabel = when {
            // The money leaves the account.
            isTransfer || isInvestment -> R.string.transaction_form_from_account
            // The money comes back into the account.
            uiState.isRefundShown -> R.string.transaction_form_to_account
            else -> R.string.transaction_form_account
        }
        SectionLabel(text = stringResource(accountLabel))
        AccountPicker(
            accounts = uiState.accounts,
            selectedAccountId = uiState.selectedAccountId,
            onAccountChange = onAccountChange
        )
        FieldError(error = uiState.accountError)
        if (isTransfer) {
            SectionLabel(text = stringResource(R.string.transaction_form_to_account))
            AccountPicker(
                accounts = uiState.accounts,
                selectedAccountId = uiState.selectedToAccountId,
                onAccountChange = onToAccountChange
            )
            FieldError(error = uiState.toAccountError)
        }
        if (uiState.categoryType != null) {
            SectionLabel(text = stringResource(R.string.transaction_form_category))
            CategoryPicker(
                categories = uiState.visibleCategories,
                selectedId = uiState.selectedCategoryId,
                onCategoryChange = onCategoryChange
            )
            FieldError(error = uiState.categoryError)
        }
        if (isInvestment) {
            Text(
                text = stringResource(R.string.transaction_form_investment_hint),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
        // Date and Save share one row, like in the mockup.
        Row(
            modifier = Modifier
                .padding(top = 16.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DateField(
                date = uiState.date,
                onDateChange = onDateChange,
                modifier = Modifier.fillMaxHeight()
            )
            Button(
                onClick = onSave,
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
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
        // 6 dp, not 8: four chips have to fit "Investice" on one line.
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Not TransactionType.entries: a refund is not a chip but a switch of the expense.
        listOf(
            TransactionType.EXPENSE,
            TransactionType.INCOME,
            TransactionType.TRANSFER,
            TransactionType.INVESTMENT
        ).forEach { type ->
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
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(vertical = 12.dp)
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
private fun TransactionFormContentPreview() {
    LedgerlyTheme {
        Surface {
            TransactionFormContent(
                uiState = TransactionFormUiState(
                    categories = PreviewCategories.all,
                    selectedExpenseCategoryId = PreviewCategories.groceries.id,
                    accounts = previewAccounts,
                    selectedAccountId = 2
                ),
                onBack = {},
                onTypeChange = {},
                onRefundChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onDateChange = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionFormContentErrorsPreview() {
    LedgerlyTheme {
        Surface {
            TransactionFormContent(
                uiState = TransactionFormUiState(
                    amount = "abc",
                    accounts = previewAccounts,
                    amountError = R.string.error_amount_invalid,
                    descriptionError = R.string.error_description_empty,
                    accountError = R.string.error_account_required
                ),
                onBack = {},
                onTypeChange = {},
                onRefundChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onDateChange = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionFormContentIncomePreview() {
    LedgerlyTheme {
        Surface {
            TransactionFormContent(
                uiState = TransactionFormUiState(
                    // Edit mode: different title and a delete icon in the header.
                    editingId = 7,
                    type = TransactionType.INCOME,
                    amount = "45000",
                    description = "Salary",
                    categories = PreviewCategories.all,
                    selectedIncomeCategoryId = PreviewCategories.work.id,
                    accounts = previewAccounts,
                    selectedAccountId = 2
                ),
                onBack = {},
                onTypeChange = {},
                onRefundChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onDateChange = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TransactionFormContentTransferPreview() {
    LedgerlyTheme {
        Surface {
            TransactionFormContent(
                uiState = TransactionFormUiState(
                    type = TransactionType.TRANSFER,
                    amount = "2000",
                    description = "ATM withdrawal",
                    accounts = previewAccounts,
                    selectedAccountId = 2,
                    selectedToAccountId = 1
                ),
                onBack = {},
                onTypeChange = {},
                onRefundChange = {},
                onAmountChange = {},
                onDescriptionChange = {},
                onCategoryChange = {},
                onAccountChange = {},
                onToAccountChange = {},
                onDateChange = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}
