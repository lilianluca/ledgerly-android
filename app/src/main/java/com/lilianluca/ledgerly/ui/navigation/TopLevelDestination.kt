package com.lilianluca.ledgerly.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.lilianluca.ledgerly.R

// Screens reachable from the bottom bar. Other screens (forms) are opened on top of them.
enum class TopLevelDestination(
    val route: Any,
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    OVERVIEW(TransactionList, R.string.nav_overview, R.drawable.ic_home),
    STATISTICS(Statistics, R.string.nav_statistics, R.drawable.ic_statistics),
    ACCOUNTS(AccountList, R.string.accounts_title, R.drawable.ic_accounts),
    PROFILE(Profile, R.string.nav_profile, R.drawable.ic_profile)
}
