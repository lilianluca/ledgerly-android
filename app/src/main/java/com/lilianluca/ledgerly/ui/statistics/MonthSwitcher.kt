package com.lilianluca.ledgerly.ui.statistics

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.util.toDisplayString
import java.time.YearMonth

// "‹ December 2026 ›". A disabled arrow means there is nothing more in that direction.
@Composable
fun MonthSwitcher(
    month: YearMonth,
    canGoToPrevious: Boolean,
    canGoToNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        MonthArrow(
            iconRes = R.drawable.ic_chevron_left,
            description = stringResource(R.string.statistics_previous_month),
            enabled = canGoToPrevious,
            onClick = onPrevious
        )
        Text(
            text = month.toDisplayString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                // TalkBack reads the new month after an arrow is tapped.
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
        MonthArrow(
            iconRes = R.drawable.ic_chevron_right,
            description = stringResource(R.string.statistics_next_month),
            enabled = canGoToNext,
            onClick = onNext
        )
    }
}

@Composable
private fun MonthArrow(
    @DrawableRes iconRes: Int,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(14.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = colorScheme.surfaceContainerLow,
            contentColor = colorScheme.onSurface,
            disabledContainerColor = colorScheme.surfaceContainerLow,
            disabledContentColor = colorScheme.onSurface.copy(alpha = 0.3f)
        )
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            modifier = Modifier.size(20.dp)
        )
    }
}
