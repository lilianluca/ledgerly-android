package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toDisplayString
import com.lilianluca.ledgerly.util.toShortMonthName
import java.time.YearMonth

private val BarWidth = 14.dp
private val BarGap = 4.dp
private val ChartHeight = 120.dp

// Income and expenses of the last six months as pairs of bars, drawn by hand on a Canvas
// (no chart library). The selected month is the last pair and the only one in full color.
@Composable
fun SixMonthChartCard(months: List<MonthTotals>, modifier: Modifier = Modifier) {
    val incomeColor = MaterialTheme.colorScheme.income
    val expenseColor = MaterialTheme.colorScheme.primary
    // Both kinds of bars share one scale, so a tall income bar next to a short expense bar
    // means money was left over.
    val largest = months.maxOfOrNull { maxOf(it.income, it.expenses) } ?: 0
    val incomeLabel = stringResource(R.string.statistics_income)
    val expensesLabel = stringResource(R.string.statistics_expenses)

    // A drawing has nothing for TalkBack to read, so the card describes the numbers instead.
    // Not joinToString { } as the IDE suggests: its lambda is not inline, so stringResource
    // (a @Composable call) is not allowed in it; map's lambda is inline, so it is.
    @Suppress("SimplifiableCallChain")
    val description = months.map { month ->
        stringResource(
            R.string.statistics_chart_month_description,
            month.month.toDisplayString(),
            month.income.toCzk(),
            month.expenses.toCzk()
        )
    }.joinToString(separator = ". ")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
                .clearAndSetSemantics { contentDescription = description }
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendItem(label = incomeLabel, color = incomeColor)
                LegendItem(label = expensesLabel, color = expenseColor)
            }
            Canvas(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .height(ChartHeight)
            ) {
                // Each month gets an equal slot; its pair of bars is centered in it.
                val slot = size.width / months.size
                val pairWidth = BarWidth.toPx() * 2 + BarGap.toPx()
                months.forEachIndexed { index, month ->
                    val alpha = if (index == months.lastIndex) 1f else 0.55f
                    val left = slot * index + (slot - pairWidth) / 2
                    drawBar(left, month.income, largest, incomeColor.copy(alpha = alpha))
                    drawBar(
                        left + BarWidth.toPx() + BarGap.toPx(),
                        month.expenses,
                        largest,
                        expenseColor.copy(alpha = alpha)
                    )
                }
            }
            Row(modifier = Modifier.padding(top = 6.dp)) {
                months.forEachIndexed { index, month ->
                    val isSelected = index == months.lastIndex
                    Text(
                        text = month.month.toShortMonthName(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        // Same slots as the Canvas, so each label sits under its bars.
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// One rounded bar standing on the bottom edge. Canvas y grows downwards, so the top of
// the bar is the height minus the bar's length. An empty month draws nothing.
private fun DrawScope.drawBar(left: Float, amount: Long, largest: Long, color: Color) {
    if (amount <= 0 || largest <= 0) return
    // At least a few pixels, so a small amount is still visible next to a large one.
    val barHeight = (size.height * amount / largest).coerceAtLeast(4.dp.toPx())
    drawRoundRect(
        color = color,
        topLeft = Offset(left, size.height - barHeight),
        size = Size(BarWidth.toPx(), barHeight),
        cornerRadius = CornerRadius(5.dp.toPx())
    )
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(3.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SixMonthChartCardPreview() {
    val december = YearMonth.of(2026, 12)
    val sample = listOf(
        4200000L to 1820000L,
        4200000L to 2140000L,
        4450000L to 1690000L,
        0L to 1980000L,
        4300000L to 1370000L,
        4500000L to 1537190L
    )
    LedgerlyTheme {
        Surface {
            SixMonthChartCard(
                months = sample.mapIndexed { index, (income, expenses) ->
                    MonthTotals(december.minusMonths(5L - index), income, expenses)
                },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
