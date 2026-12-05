package com.lilianluca.ledgerly.ui.transactions

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toDisplayString
import java.time.YearMonth

@Composable
fun MonthSummaryCard(
    month: YearMonth,
    spent: Long,
    income: Long,
    spentPercent: Int?,
    modifier: Modifier = Modifier
) {
    // Without income any spending fills the whole bar.
    val progress = spentPercent?.let { (it / 100f).coerceAtMost(1f) } ?: if (spent > 0) 1f else 0f
    val isOverIncome = spent > income

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = month.toDisplayString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LabeledAmount(
                    label = stringResource(R.string.transactions_month_spent),
                    amount = spent.toCzk(),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                LabeledAmount(
                    label = stringResource(R.string.transactions_month_income),
                    amount = income.toCzk(),
                    color = MaterialTheme.colorScheme.income,
                    modifier = Modifier.weight(1f)
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .height(10.dp),
                color = if (isOverIncome) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                strokeCap = StrokeCap.Round,
                // Material 3 draws a gap and a dot at the end by default; the mockup has a plain bar.
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Text(
                text = if (spentPercent != null) {
                    stringResource(R.string.transactions_month_ratio, spentPercent)
                } else {
                    stringResource(R.string.transactions_month_no_income)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun LabeledAmount(
    label: String,
    amount: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        // Shrinks a large amount to stay on one line instead of breaking it in the middle.
        Text(
            text = amount,
            style = MaterialTheme.typography.titleLarge,
            color = color,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 14.sp,
                maxFontSize = MaterialTheme.typography.titleLarge.fontSize
            )
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MonthSummaryCardPreview() {
    LedgerlyTheme {
        Surface {
            MonthSummaryCard(
                month = YearMonth.of(2026, 12),
                spent = 1537190,
                income = 4500000,
                spentPercent = 34
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MonthSummaryCardOverIncomePreview() {
    LedgerlyTheme {
        Surface {
            MonthSummaryCard(
                month = YearMonth.of(2026, 12),
                spent = 1537190,
                income = 1000000,
                spentPercent = 153
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MonthSummaryCardNoIncomePreview() {
    LedgerlyTheme {
        Surface {
            MonthSummaryCard(
                month = YearMonth.of(2026, 12),
                spent = 1537190,
                income = 0,
                spentPercent = null
            )
        }
    }
}
