package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lilianluca.ledgerly.ui.accounts.AccountsScreen
import com.lilianluca.ledgerly.ui.addaccount.AddAccountScreen
import com.lilianluca.ledgerly.ui.addtransaction.AddTransactionScreen
import com.lilianluca.ledgerly.ui.transactions.TransactionsScreen

@Composable
fun LedgerlyNavHost(
    navController: NavHostController,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TransactionList,
        modifier = modifier,
        // By default back shrinks the screen to 70 % (scaleOut). A plain cross-fade, the same
        // as for forward navigation, looks calmer; the back button works the same either way.
        predictivePopEnterTransition = { fadeIn() },
        predictivePopExitTransition = { fadeOut() }
    ) {
        composable<TransactionList> {
            Screen {
                TransactionsScreen(contentPadding = PaddingValues(bottom = bottomPadding))
            }
        }
        composable<AddTransaction> {
            Screen {
                AddTransactionScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    modifier = Modifier.padding(bottom = bottomPadding)
                )
            }
        }
        composable<AccountList> {
            Screen {
                AccountsScreen(
                    onNavigateToAdd = { navController.navigate(AddAccount) },
                    contentPadding = PaddingValues(bottom = bottomPadding)
                )
            }
        }
        composable<AddAccount> {
            Screen {
                AddAccountScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    modifier = Modifier.padding(bottom = bottomPadding)
                )
            }
        }
    }
}

// Screens must not be transparent: during a transition two screens are drawn at once,
// and without a background they would show through each other.
@Composable
private fun Screen(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        content()
    }
}
