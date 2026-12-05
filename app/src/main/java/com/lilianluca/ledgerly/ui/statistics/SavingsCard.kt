package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.essential
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.MINUS_SIGN
import com.lilianluca.ledgerly.util.toCzk
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt

private val DonutSize = 132.dp
private val DonutRadius = 52.dp
private val DonutStroke = 18.dp

// Gap between two parts of the ring, measured along the circle.
private val PartGap = 3.dp

// One part of the ring and its row in the legend.
private data class DonutPart(
    val label: String,
    val amount: Long,
    val color: Color,
    val note: String? = null
)

// Where the month's income went, as one ring: what was left, essential and discretionary
// spending. When the income does not cover the expenses (or there is none), the ring shows
// only the expenses and a line under it says what happened.
@Composable
fun SavingsCard(
    income: Long,
    essential: Long,
    discretionary: Long,
    savingsRatePercent: Int?,
    modifier: Modifier = Modifier
) {
    val expenses = essential + discretionary
    val remaining = income - expenses
    val incomeCoversExpenses = income > 0 && remaining >= 0
    // All shares are of this whole: the income, or the expenses when it cannot hold them.
    val base = if (incomeCoversExpenses) income else expenses
    fun share(amount: Long): Int = if (base > 0) (amount * 100.0 / base).roundToInt() else 0

    val essentialPart = DonutPart(
        label = stringResource(R.string.category_essential),
        amount = essential,
        color = MaterialTheme.colorScheme.essential
    )
    val discretionaryPart = DonutPart(
        label = stringResource(R.string.category_discretionary),
        amount = discretionary,
        color = MaterialTheme.colorScheme.primary,
        // Of the income the discretionary part looks small; its share of the spending says
        // how much of what was spent were "wants".
        note = if (incomeCoversExpenses && expenses > 0) {
            stringResource(
                R.string.statistics_share,
                (discretionary * 100.0 / expenses).roundToInt()
            )
        } else {
            null
        }
    )
    val parts = if (incomeCoversExpenses) {
        listOf(
            DonutPart(
                label = stringResource(R.string.statistics_remaining),
                amount = remaining,
                color = MaterialTheme.colorScheme.income
            ),
            essentialPart,
            discretionaryPart
        )
    } else {
        listOf(essentialPart, discretionaryPart)
    }

    val message = when {
        savingsRatePercent == null -> stringResource(R.string.statistics_no_income)
        savingsRatePercent < 0 -> stringResource(
            R.string.statistics_overspent,
            (-remaining).toCzk()
        )
        else -> null
    }
    val description = if (incomeCoversExpenses) {
        stringResource(
            R.string.statistics_savings_description,
            share(remaining),
            share(essential),
            share(discretionary)
        )
    } else {
        stringResource(
            R.string.statistics_spending_description,
            share(essential),
            share(discretionary)
        )
    }
    val fullDescription = listOfNotNull(description, message).joinToString(separator = ". ")

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .clearAndSetSemantics { contentDescription = fullDescription }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Donut(parts = parts, base = base, savingsRatePercent = savingsRatePercent)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    parts.forEach { part ->
                        LegendRow(part = part, sharePercent = share(part.amount))
                    }
                }
            }
            if (message != null) {
                HorizontalDivider(
                    modifier = Modifier.padding(top = 12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (savingsRatePercent == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun Donut(parts: List<DonutPart>, base: Long, savingsRatePercent: Int?) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(modifier = Modifier.size(DonutSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(DonutSize)) {
            val radius = DonutRadius.toPx()
            val stroke = Stroke(width = DonutStroke.toPx())
            // drawArc takes the square around the circle the stroke is centered on.
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)
            drawArc(trackColor, 0f, 360f, useCenter = false, topLeft, arcSize, style = stroke)
            if (base <= 0) return@Canvas

            // The gap is a length on the circle; as an angle it is that part of 360°.
            val gapDegrees = PartGap.toPx() / (2 * PI.toFloat() * radius) * 360f
            // 0° is at 3 o'clock in Compose; the ring starts at 12 like a clock.
            var start = -90f
            parts.forEach { part ->
                val sweep = part.amount.toFloat() / base * 360f
                if (sweep - gapDegrees > 0f) {
                    drawArc(
                        color = part.color,
                        startAngle = start,
                        sweepAngle = sweep - gapDegrees,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                }
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = when {
                    savingsRatePercent == null -> "—"
                    savingsRatePercent < 0 ->
                        "$MINUS_SIGN" +
                            stringResource(R.string.statistics_percent, abs(savingsRatePercent))
                    else -> stringResource(R.string.statistics_percent, savingsRatePercent)
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (savingsRatePercent != null && savingsRatePercent < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = stringResource(
                    when {
                        savingsRatePercent == null -> R.string.statistics_savings_no_income
                        savingsRatePercent < 0 -> R.string.statistics_savings_overspent
                        else -> R.string.statistics_savings_left
                    }
                ),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendRow(part: DonutPart, sharePercent: Int) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(part.color, RoundedCornerShape(3.dp))
            )
            Text(text = part.label, style = MaterialTheme.typography.labelMedium, color = muted)
        }
        // "13 250,40 Kč · 29 %": the amount stands out, the share is quieter.
        val share = stringResource(R.string.statistics_percent, sharePercent)
        Text(
            text = buildAnnotatedString {
                append(part.amount.toCzk())
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = muted)) {
                    append(" · $share")
                }
            },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
        if (part.note != null) {
            Text(
                text = part.note,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SavingsCardPreview() {
    LedgerlyTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SavingsCard(
                    income = 4500000,
                    essential = 1325040,
                    discretionary = 212150,
                    savingsRatePercent = 66
                )
                SavingsCard(
                    income = 4500000,
                    essential = 4020000,
                    discretionary = 1210000,
                    savingsRatePercent = -16
                )
                SavingsCard(
                    income = 0,
                    essential = 4020000,
                    discretionary = 1210000,
                    savingsRatePercent = null
                )
            }
        }
    }
}
