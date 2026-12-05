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
import androidx.compose.ui.unit.dp
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme
import com.lilianluca.ledgerly.ui.theme.isDark

// Icon and pastel colors of a tile; each has a light and a dark variant (container, content).
enum class IconTile(
    @param:DrawableRes val iconRes: Int,
    val lightContainer: Color,
    val lightContent: Color,
    val darkContainer: Color,
    val darkContent: Color
) {
    FOOD(
        R.drawable.ic_category_food,
        Color(0xFFFFEDD5),
        Color(0xFFC2410C),
        Color(0xFF3A2614),
        Color(0xFFFDBA74)
    ),
    TRANSPORT(
        R.drawable.ic_category_transport,
        Color(0xFFDBEAFE),
        Color(0xFF1D4ED8),
        Color(0xFF13294A),
        Color(0xFF93C5FD)
    ),
    HOUSING(
        R.drawable.ic_category_housing,
        Color(0xFFEDE9FE),
        Color(0xFF6D28D9),
        Color(0xFF2A1F4A),
        Color(0xFFC4B5FD)
    ),
    ENTERTAINMENT(
        R.drawable.ic_category_entertainment,
        Color(0xFFFCE7F3),
        Color(0xFFBE185D),
        Color(0xFF3D1830),
        Color(0xFFF9A8D4)
    ),
    OTHER(
        R.drawable.ic_category_other,
        Color(0xFFE9E9EF),
        Color(0xFF374151),
        Color(0xFF2A2A33),
        Color(0xFFD1D5DB)
    ),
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

val AccountType.iconTile: IconTile
    get() = when (this) {
        AccountType.CASH -> IconTile.CASH
        AccountType.CHECKING -> IconTile.CHECKING
        AccountType.SAVINGS -> IconTile.SAVINGS
    }

val Category.iconTile: IconTile
    get() = when (this) {
        Category.FOOD -> IconTile.FOOD
        Category.TRANSPORT -> IconTile.TRANSPORT
        Category.HOUSING -> IconTile.HOUSING
        Category.ENTERTAINMENT -> IconTile.ENTERTAINMENT
        Category.OTHER -> IconTile.OTHER
    }

// An expense is shown by its category, income and transfer by their type.
val Transaction.iconTile: IconTile
    get() = when (type) {
        TransactionType.EXPENSE -> category?.iconTile ?: IconTile.OTHER
        TransactionType.INCOME -> IconTile.INCOME
        TransactionType.TRANSFER -> IconTile.TRANSFER
    }

@Composable
fun IconTileBox(tile: IconTile, modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.isDark
    Box(
        modifier = modifier
            .size(40.dp)
            .background(
                color = if (isDark) tile.darkContainer else tile.lightContainer,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(tile.iconRes),
            // decorative: the category name is written next to it
            contentDescription = null,
            tint = if (isDark) tile.darkContent else tile.lightContent,
            modifier = Modifier.size(20.dp)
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
                IconTile.entries.forEach { IconTileBox(tile = it) }
            }
        }
    }
}
