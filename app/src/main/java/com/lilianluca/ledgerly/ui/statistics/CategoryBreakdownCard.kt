package com.lilianluca.ledgerly.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.label
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.isDark
import com.lilianluca.ledgerly.ui.tileStyle
import com.lilianluca.ledgerly.util.toCzk
import java.time.YearMonth

// Where the money went: one row per category with its amount, a bar, its share of the
// month's expenses and the change against the previous month.
@Composable
fun CategoryBreakdownCard(
    categories: List<CategoryStats>,
    largestAmount: Long,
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
        if (categories.isEmpty()) {
            Text(
                text = stringResource(R.string.statistics_no_expenses),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp)
            )
        } else {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                categories.forEach { stats ->
                    CategoryRow(
                        stats = stats,
                        largestAmount = largestAmount,
                        changesInCrowns = changesInCrowns,
                        previousMonth = previousMonth
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(
    stats: CategoryStats,
    largestAmount: Long,
    changesInCrowns: Boolean,
    previousMonth: YearMonth
) {
    val tile = stats.category.tileStyle
    val barColor = if (MaterialTheme.colorScheme.isDark) tile.darkContent else tile.lightContent
    // At least a sliver, so a tiny category still shows its color; a category whose refunds
    // covered its spending (0 Kč) has an empty bar.
    val fraction = if (stats.amount > 0 && largestAmount > 0) {
        (stats.amount.toFloat() / largestAmount).coerceIn(0.02f, 1f)
    } else {
        0f
    }

    Row(
        modifier = Modifier
            .padding(vertical = 10.dp)
            // TalkBack reads the whole row at once: name, amount, share and change.
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTileBox(style = tile)
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stats.category.label(),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(text = stats.amount.toCzk(), style = MaterialTheme.typography.titleSmall)
            }
            // Plain layout is enough for a bar: fillMaxWidth(fraction) is CSS "width: 42%".
            Box(
                modifier = Modifier
                    .padding(top = 7.dp)
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
            Row(modifier = Modifier.padding(top = 5.dp)) {
                Text(
                    // A small but real amount would round to "0 %", which looks like nothing.
                    text = if (stats.sharePercent == 0 && stats.amount > 0) {
                        stringResource(R.string.statistics_share_below_one)
                    } else {
                        stringResource(R.string.statistics_share, stats.sharePercent)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                // A category new this month has nothing to compare with.
                stats.changePercent?.let { percent ->
                    val label = changeLabel(
                        change = stats.change,
                        percent = percent,
                        inCrowns = changesInCrowns,
                        previousMonth = previousMonth
                    )
                    Text(
                        text = label.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = label.color,
                        modifier = Modifier.clearAndSetSemantics {
                            contentDescription = label.description
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryBreakdownCardPreview() {
    LedgerlyTheme {
        Surface {
            CategoryBreakdownCard(
                categories = listOf(
                    CategoryStats(PreviewCategories.housing, 650000, 42, 650000),
                    CategoryStats(PreviewCategories.groceries, 483040, 31, 447260),
                    CategoryStats(PreviewCategories.transport, 192000, 12, 225880),
                    CategoryStats(PreviewCategories.entertainment, 145000, 9, 0)
                ),
                largestAmount = 650000,
                changesInCrowns = false,
                previousMonth = YearMonth.of(2026, 11),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
