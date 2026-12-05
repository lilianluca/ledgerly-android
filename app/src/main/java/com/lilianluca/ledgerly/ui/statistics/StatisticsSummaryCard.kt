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
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.unit.sp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.LabeledAmount
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.toCzk
import java.time.YearMonth

// The month in numbers: expenses with their change against the previous month, then income
// and what is left of it.
@Composable
fun StatisticsSummaryCard(
    expenses: Long,
    income: Long,
    remaining: Long,
    expenseChange: Long,
    expenseChangePercent: Int?,
    changesInCrowns: Boolean,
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
            // The chip sits on the label's line, where there is room; FlowRow moves it under
            // the label when even that is too narrow (large system font, long month name).
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.statistics_expenses),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Without expenses in the previous month there is nothing to compare with.
                if (expenseChangePercent != null) {
                    ChangeChip(
                        changeLabel(
                            change = expenseChange,
                            percent = expenseChangePercent,
                            inCrowns = changesInCrowns,
                            previousMonth = previousMonth
                        )
                    )
                }
            }
            // A large amount shrinks to stay on one line, like the amounts below.
            Text(
                text = expenses.toCzk(),
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 18.sp,
                    maxFontSize = MaterialTheme.typography.headlineMedium.fontSize
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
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
                    // Red when more was spent than came in, as in the K4 mockup.
                    color = if (remaining < 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ChangeChip(label: ChangeLabel) {
    Text(
        text = label.text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = label.color,
        maxLines = 1,
        modifier = Modifier
            .background(label.color.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clearAndSetSemantics { contentDescription = label.description }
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
                    expenseChange = 167190,
                    expenseChangePercent = 12,
                    changesInCrowns = false,
                    previousMonth = YearMonth.of(2026, 11)
                )
                StatisticsSummaryCard(
                    expenses = 1200000,
                    income = 1000000,
                    remaining = -200000,
                    expenseChange = -104348,
                    expenseChangePercent = -8,
                    changesInCrowns = true,
                    previousMonth = YearMonth.of(2026, 11)
                )
            }
        }
    }
}
