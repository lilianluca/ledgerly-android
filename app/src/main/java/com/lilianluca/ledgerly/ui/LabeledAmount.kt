package com.lilianluca.ledgerly.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

// A small label with an amount under it; used in the month summaries (overview, statistics).
@Composable
fun LabeledAmount(label: String, amount: String, color: Color, modifier: Modifier = Modifier) {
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
