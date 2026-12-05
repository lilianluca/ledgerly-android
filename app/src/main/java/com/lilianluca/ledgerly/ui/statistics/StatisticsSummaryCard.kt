package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.LabeledAmount
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toMonthName
import java.time.YearMonth
import kotlin.math.absoluteValue

// The month in numbers: expenses with their change against the previous month, then income
// and what is left of it.
@Composable
fun StatisticsSummaryCard(
    expenses: Long,
    income: Long,
    remaining: Long,
    expenseChangePercent: Int?,
    previousMonth: YearMonth,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.statistics_expenses),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // FlowRow puts the chip under a long amount instead of squeezing it.
            FlowRow(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = expenses.toCzk(), style = MaterialTheme.typography.headlineMedium)
                // Without expenses in the previous month there is nothing to compare with.
                if (expenseChangePercent != null) {
                    ChangeChip(percent = expenseChangePercent, previousMonth = previousMonth)
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LabeledAmount(
                    label = stringResource(R.string.statistics_income),
                    amount = income.toCzk(),
                    color = MaterialTheme.colorScheme.income,
                    modifier = Modifier.weight(1f)
                )
                LabeledAmount(
                    label = stringResource(R.string.statistics_remaining),
                    amount = if (remaining > 0) "+${remaining.toCzk()}" else remaining.toCzk(),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// "▲ 12 % vs. November". More spending is red (bad news), less is green, no change is muted.
@Composable
private fun ChangeChip(percent: Int, previousMonth: YearMonth) {
    val monthName = previousMonth.toMonthName()
    val value = stringResource(R.string.statistics_percent, percent.absoluteValue)
    val arrow = when {
        percent > 0 -> "▲ "
        percent < 0 -> "▼ "
        else -> ""
    }
    val color = when {
        percent > 0 -> MaterialTheme.colorScheme.error
        percent < 0 -> MaterialTheme.colorScheme.income
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    // TalkBack would read the arrow as "black up-pointing triangle", so it gets a sentence.
    val description = when {
        percent > 0 -> stringResource(R.string.statistics_change_up_description, value, monthName)
        percent < 0 -> stringResource(R.string.statistics_change_down_description, value, monthName)
        else -> stringResource(R.string.statistics_change_none_description, monthName)
    }
    Text(
        text = stringResource(R.string.statistics_change_vs, arrow + value, monthName),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clearAndSetSemantics { contentDescription = description }
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StatisticsSummaryCardPreview() {
    LedgerlyTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatisticsSummaryCard(
                    expenses = 1537190,
                    income = 4500000,
                    remaining = 2962810,
                    expenseChangePercent = 12,
                    previousMonth = YearMonth.of(2026, 11)
                )
                StatisticsSummaryCard(
                    expenses = 1200000,
                    income = 1000000,
                    remaining = -200000,
                    expenseChangePercent = -8,
                    previousMonth = YearMonth.of(2026, 11)
                )
            }
        }
    }
}
