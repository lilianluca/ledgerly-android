package com.lilianluca.ledgerly.ui.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.isDark

@Composable
fun LedgerlyBottomBar(
    selected: TopLevelDestination?,
    onNavigate: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    // Like the mockup: a dark bar on the light background; in the dark theme a lighter one.
    val containerColor = if (colorScheme.isDark) {
        colorScheme.surfaceContainerHighest
    } else {
        colorScheme.inverseSurface
    }
    val contentColor = if (colorScheme.isDark) {
        colorScheme.onSurface
    } else {
        colorScheme.inverseOnSurface
    }

    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Two tabs on each side of +, like the mockup.
            DestinationItem(TopLevelDestination.OVERVIEW, selected, onNavigate)
            DestinationItem(TopLevelDestination.STATISTICS, selected, onNavigate)
            FilledIconButton(
                onClick = onAdd,
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(17.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.transactions_add)
                )
            }
            DestinationItem(TopLevelDestination.ACCOUNTS, selected, onNavigate)
            DestinationItem(TopLevelDestination.PROFILE, selected, onNavigate)
        }
    }
}

// Icon only, no label. The label is still there for TalkBack (contentDescription).
// Modifier.selectable sets the click, the selected state and Role.Tab together, so TalkBack
// reads e.g. "Overview, tab, selected". (IconButton would set its own Button role over it.)
@Composable
private fun DestinationItem(
    destination: TopLevelDestination,
    selected: TopLevelDestination?,
    onNavigate: (TopLevelDestination) -> Unit
) {
    val isSelected = destination == selected
    val contentColor = LocalContentColor.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .selectable(
                selected = isSelected,
                onClick = { onNavigate(destination) },
                role = Role.Tab,
                interactionSource = null,
                indication = ripple(bounded = false, radius = 24.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(destination.iconRes),
            contentDescription = stringResource(destination.labelRes),
            tint = if (isSelected) contentColor else contentColor.copy(alpha = 0.55f)
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LedgerlyBottomBarPreview() {
    LedgerlyTheme {
        Surface {
            LedgerlyBottomBar(
                selected = TopLevelDestination.OVERVIEW,
                onNavigate = {},
                onAdd = {}
            )
        }
    }
}
