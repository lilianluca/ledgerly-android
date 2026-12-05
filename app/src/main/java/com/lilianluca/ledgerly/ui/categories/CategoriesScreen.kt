package com.lilianluca.ledgerly.ui.categories

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.data.CategoryRemoval
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.ui.FormHeader
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.PreviewCategories
import com.lilianluca.ledgerly.ui.SegmentedOption
import com.lilianluca.ledgerly.ui.SegmentedToggle
import com.lilianluca.ledgerly.ui.label
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.tileStyle

@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    onAdd: (CategoryType) -> Unit,
    onCategoryClick: (Long) -> Unit,
    // Id of a category the edit form asked to remove, or null.
    removeRequest: Long?,
    onRemoveRequestHandled: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: CategoriesViewModel = viewModel(factory = CategoriesViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentlyRemoved by viewModel.recentlyRemoved.collectAsStateWithLifecycle()

    // The same flow as removing an account in AccountsScreen.
    LaunchedEffect(removeRequest) {
        if (removeRequest != null) {
            viewModel.removeCategory(removeRequest)
            onRemoveRequestHandled()
        }
    }

    val deleted = stringResource(R.string.category_deleted)
    val archived = stringResource(R.string.category_archived_message)
    val undo = stringResource(R.string.action_undo)
    LaunchedEffect(recentlyRemoved) {
        val removed = recentlyRemoved ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            // Archiving is worth saying: the category stays, in the archived section.
            message = if (removed.removal == CategoryRemoval.ARCHIVED) archived else deleted,
            actionLabel = undo,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoRemove()
        } else {
            viewModel.clearRecentlyRemoved()
        }
    }

    CategoriesContent(
        uiState = uiState,
        onBack = onBack,
        onAdd = { onAdd(uiState.selectedType) },
        onCategoryClick = onCategoryClick,
        onTypeChange = viewModel::onTypeChange,
        onShowArchivedChange = viewModel::onShowArchivedChange,
        modifier = modifier
    )
}

@Composable
fun CategoriesContent(
    uiState: CategoriesUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onCategoryClick: (Long) -> Unit,
    onTypeChange: (CategoryType) -> Unit,
    onShowArchivedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // A plain scrolling Column: at most a few dozen rows, and the rows sit inside cards,
    // which a LazyColumn would have to split up.
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FormHeader(
            title = stringResource(R.string.categories_title),
            onBack = onBack,
            action = {
                IconButton(onClick = onAdd) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.categories_add),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
        val types = listOf(CategoryType.EXPENSE, CategoryType.INCOME)
        SegmentedToggle(
            options = listOf(
                SegmentedOption(
                    label = stringResource(R.string.categories_tab_expenses),
                    description = stringResource(R.string.categories_tab_expenses_description)
                ),
                SegmentedOption(
                    label = stringResource(R.string.categories_tab_income),
                    description = stringResource(R.string.categories_tab_income_description)
                )
            ),
            selectedIndex = types.indexOf(uiState.selectedType),
            onSelect = { index -> onTypeChange(types[index]) },
            optionWidth = null,
            textStyle = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
        // While loading, only the header and tabs: no empty card that fills in a moment later.
        if (uiState.isLoading) return@Column
        CategoryCard(categories = uiState.active, onCategoryClick = onCategoryClick)
        // Always shown, as in the mockup (also with 0), so it is clear where archived ones go.
        ArchivedToggle(
            count = uiState.archived.size,
            isOpen = uiState.showArchived,
            onClick = { onShowArchivedChange(!uiState.showArchived) }
        )
        if (uiState.showArchived && uiState.archived.isNotEmpty()) {
            CategoryCard(categories = uiState.archived, onCategoryClick = onCategoryClick)
        }
    }
}

@Composable
private fun CategoryCard(categories: List<Category>, onCategoryClick: (Long) -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            categories.forEach { category ->
                CategoryRow(category = category, onClick = { onCategoryClick(category.id) })
            }
        }
    }
}

@Composable
private fun CategoryRow(category: Category, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTileBox(style = category.tileStyle, size = 36.dp)
        Text(
            text = category.label(),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        // Only expenses are split into needs and wants; the statistics use it later.
        if (category.type == CategoryType.EXPENSE) EssentialChip(isEssential = category.isEssential)
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            // decorative: the whole row opens the category
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

// Essential is quiet (gray); discretionary is tinted with the accent, so the "wants" stand
// out a little, like in the mockup.
@Composable
private fun EssentialChip(isEssential: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isEssential) colorScheme.surfaceContainerHigh else colorScheme.primaryContainer,
        contentColor = if (isEssential) {
            colorScheme.onSurfaceVariant
        } else {
            colorScheme.onPrimaryContainer
        }
    ) {
        Text(
            text = stringResource(
                if (isEssential) R.string.category_essential else R.string.category_discretionary
            ),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun ArchivedToggle(count: Int, isOpen: Boolean, onClick: () -> Unit) {
    // With nothing archived there is nothing to open; the row only shows the 0.
    val isEnabled = count > 0
    val description = stringResource(
        if (isOpen) R.string.categories_archived_hide else R.string.categories_archived_show
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = isEnabled, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.categories_archived),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(text = count.toString(), style = MaterialTheme.typography.titleSmall)
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                // The right-pointing chevron turned to point down (closed) or up (open).
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(18.dp)
                    .rotate(if (isOpen) -90f else 90f)
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesContentPreview() {
    LedgerlyTheme {
        Surface {
            CategoriesContent(
                uiState = CategoriesUiState(
                    categories = PreviewCategories.all +
                        PreviewCategories.gifts.copy(
                            id = 99,
                            name = "Old hobby",
                            isArchived = true
                        ),
                    showArchived = true
                ),
                onBack = {},
                onAdd = {},
                onCategoryClick = {},
                onTypeChange = {},
                onShowArchivedChange = {}
            )
        }
    }
}
