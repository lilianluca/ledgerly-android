package com.lilianluca.ledgerly.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

// One choice of a SegmentedToggle: the short text on it and the words TalkBack reads instead.
data class SegmentedOption(val label: String, val description: String)

// A pill with a few short options (+ | −, % | Kč); the selected one has the card color.
// selectableGroup + selectable Surfaces make TalkBack read it as one choice, e.g.
// "Changes in percent, selected".
@Composable
fun SegmentedToggle(
    options: List<SegmentedOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // null = the options share the whole width equally (tabs across the screen).
    optionWidth: Dp? = 44.dp,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .background(colorScheme.surfaceContainerHigh, RoundedCornerShape(16.dp))
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            Surface(
                selected = isSelected,
                // Tapping the option that is already selected does nothing.
                onClick = { if (!isSelected) onSelect(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colorScheme.surfaceContainerLow else Color.Transparent,
                contentColor = if (isSelected) {
                    colorScheme.onSurface
                } else {
                    colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .then(
                        if (optionWidth !=
                            null
                        ) {
                            Modifier.width(optionWidth)
                        } else {
                            Modifier.weight(1f)
                        }
                    )
                    .fillMaxHeight()
                    .semantics { contentDescription = option.description }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = option.label, style = textStyle)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SegmentedTogglePreview() {
    LedgerlyTheme {
        Surface {
            SegmentedToggle(
                options = listOf(
                    SegmentedOption("%", "Percent"),
                    SegmentedOption("Kč", "Crowns")
                ),
                selectedIndex = 0,
                onSelect = {},
                modifier = Modifier
                    .padding(16.dp)
                    .height(40.dp),
                textStyle = MaterialTheme.typography.titleSmall
            )
        }
    }
}
