package com.lilianluca.ledgerly.ui.statistics

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.income
import com.lilianluca.ledgerly.util.toCzk
import com.lilianluca.ledgerly.util.toMonthName
import java.time.YearMonth
import kotlin.math.absoluteValue
import kotlin.math.sign

// How a change of expenses against the previous month is shown: "▲ 12 % vs. November" or
// "▲ 357,80 Kč vs. November", the sentence TalkBack reads, and the color (more spending red).
data class ChangeLabel(val text: String, val description: String, val color: Color)

// Call only when the previous month had spending (percent is known), otherwise there is
// nothing to compare with. The direction follows the shown value, so a rounded 0 % is "no change".
@Composable
fun changeLabel(
    change: Long,
    percent: Int,
    inCrowns: Boolean,
    previousMonth: YearMonth
): ChangeLabel {
    val monthName = previousMonth.toMonthName()
    val direction = if (inCrowns) change.sign else percent.sign
    if (direction == 0) {
        return ChangeLabel(
            text = stringResource(R.string.statistics_no_change),
            description = stringResource(R.string.statistics_change_none_description, monthName),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    val value = if (inCrowns) {
        change.absoluteValue.toCzk()
    } else {
        stringResource(R.string.statistics_percent, percent.absoluteValue)
    }
    val isUp = direction > 0
    return ChangeLabel(
        text = stringResource(
            R.string.statistics_change_vs,
            (if (isUp) "▲ " else "▼ ") + value,
            monthName
        ),
        // The arrow alone would be read as "black up-pointing triangle".
        description = if (isUp) {
            stringResource(R.string.statistics_change_up_description, value, monthName)
        } else {
            stringResource(R.string.statistics_change_down_description, value, monthName)
        },
        color = if (isUp) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.income
    )
}
