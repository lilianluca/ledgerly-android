package com.lilianluca.ledgerly.ui.transactionform

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

// A colored card with the amount and the description. It uses BasicTextField instead of
// OutlinedTextField: the Material field draws its own outline and colors, which we do not want here.
@Composable
fun AmountCard(
    type: TransactionType,
    amount: String,
    onAmountChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isRefund = type == TransactionType.REFUND
    val amountLabel = stringResource(
        if (isRefund) R.string.transaction_form_refund_amount else R.string.transaction_form_amount
    )
    val amountStyle = MaterialTheme.typography.displaySmall.copy(
        color = OnFormColor,
        fontWeight = FontWeight.ExtraBold
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = type.formColor, shape = RoundedCornerShape(26.dp))
            .padding(20.dp)
    ) {
        Text(
            text = amountLabel,
            style = MaterialTheme.typography.labelLarge,
            color = OnFormColor.copy(alpha = 0.85f)
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // A refund comes into the account, so it shows "+" like income in the list.
            if (isRefund) {
                Text(text = "+", style = amountStyle)
            }
            BasicTextField(
                value = amount,
                onValueChange = onAmountChange,
                singleLine = true,
                textStyle = amountStyle,
                cursorBrush = SolidColor(OnFormColor),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                // As wide as the number (IntrinsicSize.Min), so the currency follows it; weight with
                // fill = false only caps it, so a long number does not push the currency off the card.
                modifier = Modifier
                    .weight(1f, fill = false)
                    .width(IntrinsicSize.Min)
                    .semantics { contentDescription = amountLabel },
                decorationBox = { innerTextField ->
                    Placeholder(text = "0", show = amount.isEmpty(), style = amountStyle) {
                        innerTextField()
                    }
                }
            )
            Text(
                text = stringResource(R.string.currency_czk),
                style = MaterialTheme.typography.headlineSmall,
                color = OnFormColor.copy(alpha = 0.85f),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        val descriptionStyle = MaterialTheme.typography.bodyLarge.copy(
            color = OnFormColor,
            fontWeight = FontWeight.SemiBold
        )
        val descriptionLabel = stringResource(R.string.transaction_form_description)
        BasicTextField(
            value = description,
            onValueChange = onDescriptionChange,
            singleLine = true,
            textStyle = descriptionStyle,
            cursorBrush = SolidColor(OnFormColor),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .background(
                    color = OnFormColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics { contentDescription = descriptionLabel },
            decorationBox = { innerTextField ->
                Placeholder(
                    text = descriptionLabel,
                    show = description.isEmpty(),
                    style = descriptionStyle
                ) {
                    innerTextField()
                }
            }
        )
    }
}

// Shows a faded hint under the empty field, like the label of a Material text field.
@Composable
private fun Placeholder(
    text: String,
    show: Boolean,
    style: TextStyle,
    content: @Composable () -> Unit
) {
    Box {
        if (show) {
            Text(text = text, style = style, color = OnFormColor.copy(alpha = 0.5f))
        }
        content()
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AmountCardPreview() {
    LedgerlyTheme {
        Surface {
            AmountCard(
                type = TransactionType.EXPENSE,
                amount = "459,90",
                onAmountChange = {},
                description = "Groceries",
                onDescriptionChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AmountCardEmptyIncomePreview() {
    LedgerlyTheme {
        Surface {
            AmountCard(
                type = TransactionType.INCOME,
                amount = "",
                onAmountChange = {},
                description = "",
                onDescriptionChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
