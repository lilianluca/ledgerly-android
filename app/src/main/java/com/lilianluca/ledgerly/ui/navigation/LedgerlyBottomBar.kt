package com.lilianluca.ledgerly.ui.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

@Composable
fun LedgerlyBottomBar(
    selected: TopLevelDestination?,
    onNavigate: (TopLevelDestination) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    // A floating rounded bar instead of the edge-to-edge NavigationBar, like in the mockup.
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DestinationItem(TopLevelDestination.OVERVIEW, selected, onNavigate)
            FilledIconButton(
                onClick = onAdd,
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.transactions_add)
                )
            }
            DestinationItem(TopLevelDestination.ACCOUNTS, selected, onNavigate)
        }
    }
}

// NavigationBarItem is an extension on RowScope, so it works in our own Row, not only in NavigationBar.
@Composable
private fun RowScope.DestinationItem(
    destination: TopLevelDestination,
    selected: TopLevelDestination?,
    onNavigate: (TopLevelDestination) -> Unit
) {
    NavigationBarItem(
        selected = destination == selected,
        onClick = { onNavigate(destination) },
        icon = {
            Icon(painter = painterResource(destination.iconRes), contentDescription = null)
        },
        label = { Text(text = stringResource(destination.labelRes)) }
    )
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
