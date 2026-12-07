package com.lilianluca.ledgerly.ui

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.isDark

// The icon and pastel colors of a tile, with a light and a dark variant (container, content).
data class TileStyle(
    @param:DrawableRes val iconRes: Int,
    val lightContainer: Color,
    val lightContent: Color,
    val darkContainer: Color,
    val darkContent: Color
)

// Fixed tiles for things that are not user categories: income, transfer or investment without
// a category, and the account types.
enum class IconTile(
    @param:DrawableRes val iconRes: Int,
    val lightContainer: Color,
    val lightContent: Color,
    val darkContainer: Color,
    val darkContent: Color
) {
    INCOME(
        R.drawable.ic_income,
        Color(0xFFDCFCE7),
        Color(0xFF15803D),
        Color(0xFF123222),
        Color(0xFF86EFAC)
    ),
    TRANSFER(
        R.drawable.ic_transfer,
        Color(0xFFE9E9EF),
        Color(0xFF374151),
        Color(0xFF2A2A33),
        Color(0xFFD1D5DB)
    ),
    INVESTMENT(
        R.drawable.ic_invest,
        Color(0xFFFEF3C7),
        Color(0xFFB45309),
        Color(0xFF3A2E0F),
        Color(0xFFFCD34D)
    ),
    CASH(
        R.drawable.ic_account_cash,
        Color(0xFFFEF3C7),
        Color(0xFFB45309),
        Color(0xFF3A2E0F),
        Color(0xFFFCD34D)
    ),
    CHECKING(
        R.drawable.ic_accounts,
        Color(0xFFDBEAFE),
        Color(0xFF1D4ED8),
        Color(0xFF13294A),
        Color(0xFF93C5FD)
    ),
    SAVINGS(
        R.drawable.ic_account_savings,
        Color(0xFFCCFBF1),
        Color(0xFF0F766E),
        Color(0xFF0F2E2B),
        Color(0xFF5EEAD4)
    )
}

val IconTile.style: TileStyle
    get() = TileStyle(iconRes, lightContainer, lightContent, darkContainer, darkContent)

val AccountType.tileStyle: TileStyle
    get() = when (this) {
        AccountType.CASH -> IconTile.CASH
        AccountType.CHECKING -> IconTile.CHECKING
        AccountType.SAVINGS -> IconTile.SAVINGS
    }.style

// A transaction shows its category; a transfer, or income saved without one, shows its type.
val Transaction.tileStyle: TileStyle
    get() = category?.tileStyle ?: when (type) {
        TransactionType.TRANSFER -> IconTile.TRANSFER.style
        TransactionType.INVESTMENT -> IconTile.INVESTMENT.style
        else -> IconTile.INCOME.style
    }

// 40 dp is the usual size; the icon and the corners scale with it (half and 30 %), so a
// bigger or smaller tile keeps the same look.
@Composable
fun IconTileBox(style: TileStyle, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val isDark = MaterialTheme.colorScheme.isDark
    Box(
        modifier = modifier
            .size(size)
            .background(
                color = if (isDark) style.darkContainer else style.lightContainer,
                shape = RoundedCornerShape(size * 0.3f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(style.iconRes),
            // decorative: the category name is written next to it
            contentDescription = null,
            tint = if (isDark) style.darkContent else style.lightContent,
            modifier = Modifier.size(size / 2)
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun IconTileBoxPreview() {
    LedgerlyTheme {
        Surface {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconTile.entries.forEach { IconTileBox(style = it.style) }
            }
        }
    }
}
