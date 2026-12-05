package com.lilianluca.ledgerly.ui.categoryform

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.model.MAX_CATEGORY_NAME_LENGTH
import com.lilianluca.ledgerly.ui.FieldError
import com.lilianluca.ledgerly.ui.FormDeleteButton
import com.lilianluca.ledgerly.ui.FormHeader
import com.lilianluca.ledgerly.ui.FormTextField
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.SectionLabel
import com.lilianluca.ledgerly.ui.colors
import com.lilianluca.ledgerly.ui.defaultCategoryLabel
import com.lilianluca.ledgerly.ui.drawableRes
import com.lilianluca.ledgerly.ui.labelRes
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.isDark
import com.lilianluca.ledgerly.ui.tileStyleOf

private const val ICON_COLUMNS = 8
private const val COLOR_COLUMNS = 5

@Composable
fun CategoryFormContent(
    uiState: CategoryFormUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onIconChange: (CategoryIcon) -> Unit,
    onColorChange: (CategoryColor) -> Unit,
    onEssentialChange: (Boolean) -> Unit,
    onRestore: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FormHeader(
            title = stringResource(
                if (uiState.isEditing) R.string.edit_category_title else R.string.add_category_title
            ),
            onBack = onBack,
            action = if (uiState.showDelete) {
                { FormDeleteButton(onClick = onDelete, enabled = !uiState.isSaving) }
            } else {
                null
            }
        )
        // Until the values are loaded, only the header (with Back) is shown.
        if (uiState.isLoading) return@Column

        // What the field shows: the user's text, or the translated name of an untouched default.
        val shownName = uiState.name ?: defaultCategoryLabel(uiState.defaultKey)
        CategoryPreview(
            uiState = uiState,
            name = shownName,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (uiState.isArchived) ArchivedNote(onRestore = onRestore)

        SectionLabel(text = stringResource(R.string.category_form_name))
        FormTextField(
            value = shownName,
            onValueChange = onNameChange,
            label = stringResource(R.string.category_form_name),
            isError = uiState.nameError != null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )
        FieldError(uiState.nameError, Modifier, MAX_CATEGORY_NAME_LENGTH)

        SectionLabel(text = stringResource(R.string.category_form_icon))
        IconPicker(selected = uiState.icon, color = uiState.color, onIconChange = onIconChange)

        SectionLabel(text = stringResource(R.string.category_form_color))
        ColorPicker(selected = uiState.color, onColorChange = onColorChange)

        if (uiState.type == CategoryType.EXPENSE) {
            EssentialSwitch(
                isEssential = uiState.isEssential,
                onEssentialChange = onEssentialChange,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier
                .padding(top = 16.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = stringResource(R.string.action_save),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

// The category as it will look in lists, updated while the form is being filled in.
@Composable
private fun CategoryPreview(
    uiState: CategoryFormUiState,
    name: String,
    modifier: Modifier = Modifier
) {
    val typeLabel = stringResource(
        if (uiState.type == CategoryType.EXPENSE) {
            R.string.transaction_type_expense
        } else {
            R.string.transaction_type_income
        }
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IconTileBox(style = tileStyleOf(uiState.icon, uiState.color))
            Column(modifier = Modifier.weight(1f)) {
                // Before anything is typed, a muted "New category" instead of an empty line.
                val isBlank = name.isBlank()
                Text(
                    text = if (isBlank) stringResource(R.string.add_category_title) else name,
                    color = if (isBlank) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (uiState.isEditing) {
                        stringResource(
                            R.string.category_preview_subtitle,
                            typeLabel,
                            pluralStringResource(
                                R.plurals.category_transactions,
                                uiState.transactionCount,
                                uiState.transactionCount
                            )
                        )
                    } else {
                        typeLabel
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ArchivedNote(onRestore: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.category_form_archived),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRestore) { Text(stringResource(R.string.action_restore)) }
    }
}

// All icons in a grid; the selected one is drawn in the chosen color, so the picker also
// previews the color.
@Composable
private fun IconPicker(
    selected: CategoryIcon,
    color: CategoryColor,
    onIconChange: (CategoryIcon) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.isDark
    val colors = color.colors
    val selectedContainer = if (isDark) colors.darkContainer else colors.lightContainer
    val selectedContent = if (isDark) colors.darkContent else colors.lightContent
    val icons = CategoryIcon.entries
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icons.chunked(ICON_COLUMNS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { icon ->
                        val isSelected = icon == selected
                        val description = stringResource(
                            R.string.category_icon_option,
                            icons.indexOf(icon) + 1,
                            icons.size
                        )
                        Surface(
                            selected = isSelected,
                            onClick = { onIconChange(icon) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isSelected) selectedContainer else Color.Transparent,
                            contentColor = if (isSelected) {
                                selectedContent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            border = if (isSelected) BorderStroke(2.dp, selectedContent) else null,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .semantics { contentDescription = description }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(icon.drawableRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    // Empty cells keep the icons in the last row as wide as the others.
                    repeat(ICON_COLUMNS - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

// Round swatches in the strong (content) shade; the selected one gets a ring.
@Composable
private fun ColorPicker(selected: CategoryColor, onColorChange: (CategoryColor) -> Unit) {
    val isDark = MaterialTheme.colorScheme.isDark
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CategoryColor.entries.chunked(COLOR_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { color ->
                    val isSelected = color == selected
                    val swatch = if (isDark) color.colors.darkContent else color.colors.lightContent
                    val name = stringResource(color.labelRes)
                    // Each column is a cell; the swatch is a fixed circle centered in it, so it
                    // stays round whatever the screen width.
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Surface(
                            selected = isSelected,
                            onClick = { onColorChange(color) },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = if (isSelected) {
                                BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = name }
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(6.dp)
                                    .background(swatch, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EssentialSwitch(
    isEssential: Boolean,
    onEssentialChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val title = stringResource(R.string.category_form_essential)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = stringResource(R.string.category_form_essential_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = isEssential,
                onCheckedChange = onEssentialChange,
                modifier = Modifier.semantics { contentDescription = title }
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Preview(showBackground = true, heightDp = 1000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryFormContentPreview() {
    LedgerlyTheme {
        Surface {
            CategoryFormContent(
                uiState = CategoryFormUiState(
                    editingId = 2,
                    name = "Restaurants",
                    icon = CategoryIcon.CUP,
                    color = CategoryColor.AMBER,
                    transactionCount = 7
                ),
                onBack = {},
                onNameChange = {},
                onIconChange = {},
                onColorChange = {},
                onEssentialChange = {},
                onRestore = {},
                onSave = {},
                onDelete = {}
            )
        }
    }
}
