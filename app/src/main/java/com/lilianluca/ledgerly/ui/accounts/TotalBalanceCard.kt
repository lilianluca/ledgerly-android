package com.lilianluca.ledgerly.ui.accounts

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.isDark
import com.lilianluca.ledgerly.util.toCzk

@Composable
fun TotalBalanceCard(totalBalance: Long, accountCount: Int, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    // A dark card stands out on the light background; in the dark theme a lighter one does.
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

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = stringResource(R.string.accounts_total),
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = 0.8f)
            )
            Text(
                text = totalBalance.toCzk(),
                style = MaterialTheme.typography.headlineLarge,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 18.sp,
                    maxFontSize = MaterialTheme.typography.headlineLarge.fontSize
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                // Picks the plural form (one / few / many / other) by the rules of the current language.
                text = pluralStringResource(R.plurals.accounts_count, accountCount, accountCount),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .background(
                        color = contentColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TotalBalanceCardPreview() {
    LedgerlyTheme {
        Surface {
            TotalBalanceCard(totalBalance = 16913050, accountCount = 4)
        }
    }
}
