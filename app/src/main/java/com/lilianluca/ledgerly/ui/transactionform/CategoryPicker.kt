package com.lilianluca.ledgerly.ui.transactionform

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.SelectableTile
import com.lilianluca.ledgerly.ui.label
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.tileStyle

private const val COLUMNS = 3

// Category tiles in a grid. Same chunked() trick as the accounts screen:
// a lazy grid cannot live inside the scrolling form.
@Composable
fun CategoryPicker(
    categories: List<Category>,
    selectedId: Long?,
    onCategoryChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.chunked(COLUMNS).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { category ->
                    SelectableTile(
                        style = category.tileStyle,
                        label = category.label(),
                        isSelected = category.id == selectedId,
                        onClick = { onCategoryChange(category.id) },
                        labelLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                }
                // Empty cells keep the tiles in the last row as wide as the others.
                repeat(COLUMNS - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryPickerPreview() {
    LedgerlyTheme {
        Surface {
            CategoryPicker(
                categories = PreviewCategories.expenses,
                selectedId = PreviewCategories.transport.id,
                onCategoryChange = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
