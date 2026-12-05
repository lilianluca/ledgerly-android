package com.lilianluca.ledgerly.ui.profile

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lilianluca.ledgerly.BuildConfig
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.ui.IconTileBox
import com.lilianluca.ledgerly.ui.SectionLabel
import com.lilianluca.ledgerly.ui.TileStyle
import com.lilianluca.ledgerly.ui.colors
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun ProfileScreen(
    onCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(
        uiState = uiState,
        onCategoriesClick = onCategoriesClick,
        modifier = modifier,
        contentPadding = contentPadding
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = contentPadding.calculateBottomPadding() + 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_profile),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        SectionLabel(
            text = stringResource(R.string.profile_settings),
            modifier = Modifier.padding(top = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            SettingsRow(
                iconRes = R.drawable.ic_category_tag,
                title = stringResource(R.string.profile_categories),
                // Nothing while loading, so "0 · 0" does not blink before the real counts.
                subtitle = if (uiState.isLoading) {
                    ""
                } else {
                    stringResource(
                        R.string.profile_categories_summary,
                        pluralStringResource(
                            R.plurals.profile_expense_categories,
                            uiState.expenseCategoryCount,
                            uiState.expenseCategoryCount
                        ),
                        pluralStringResource(
                            R.plurals.profile_income_categories,
                            uiState.incomeCategoryCount,
                            uiState.incomeCategoryCount
                        )
                    )
                },
                onClick = onCategoriesClick
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.app_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// One line of the settings card: icon tile, title with a short summary, and an arrow.
@Composable
private fun SettingsRow(iconRes: Int, title: String, subtitle: String, onClick: () -> Unit) {
    val violet = CategoryColor.VIOLET.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconTileBox(
            style = TileStyle(
                iconRes = iconRes,
                lightContainer = violet.lightContainer,
                lightContent = violet.lightContent,
                darkContainer = violet.darkContainer,
                darkContent = violet.darkContent
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            // decorative: the whole row is the button
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileContentPreview() {
    LedgerlyTheme {
        Surface {
            ProfileContent(
                uiState = ProfileUiState(expenseCategoryCount = 12, incomeCategoryCount = 6),
                onCategoriesClick = {}
            )
        }
    }
}
