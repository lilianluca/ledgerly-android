package com.lilianluca.ledgerly.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.util.toCzk

data class AccountColors(val container: Color, val content: Color)

// Saturated cards read well on both light and dark backgrounds, so there is one variant only.
private val AccountPalette = listOf(
    AccountColors(Color(0xFF4F46E5), Color.White), // indigo
    AccountColors(Color(0xFF0F766E), Color.White), // teal
    AccountColors(Color(0xFFFBBF24), Color(0xFF1F1300)), // amber
    AccountColors(Color(0xFFDB2777), Color.White), // pink
    AccountColors(Color(0xFF0369A1), Color.White), // blue
    AccountColors(Color(0xFF7C3AED), Color.White) // violet
)

// The color is not stored: it comes from the id, so an account keeps the same color forever.
val Account.colors: AccountColors
    get() = AccountPalette[Math.floorMod(id - 1, AccountPalette.size.toLong()).toInt()]

// Fixed height, width from the caller: a fixed width in a row, half of the screen in a grid.
// colors can be overridden, e.g. for the preview of an account that has no id yet.
@Composable
fun AccountCard(
    account: Account,
    modifier: Modifier = Modifier,
    colors: AccountColors = account.colors
) {
    Column(
        modifier = modifier
            .height(120.dp)
            .background(color = colors.container, shape = RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // The type goes under the name, so a long name has the whole width in a narrow card.
        Column {
            Text(
                text = account.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(account.type.labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = colors.content.copy(alpha = 0.8f),
                maxLines = 1
            )
        }
        Text(
            text = account.balance.toCzk(),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.content,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 14.sp,
                maxFontSize = MaterialTheme.typography.headlineSmall.fontSize
            )
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AccountCardPreview() {
    LedgerlyTheme {
        Surface {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccountCard(
                    modifier = Modifier.width(200.dp),
                    account = Account(
                        id = 1,
                        name = "Air Bank",
                        type = AccountType.CHECKING,
                        balance = 4830050
                    )
                )
                AccountCard(
                    modifier = Modifier.width(200.dp),
                    account = Account(
                        id = 3,
                        name = "Cash",
                        type = AccountType.CASH,
                        balance = -42000
                    )
                )
            }
        }
    }
}
