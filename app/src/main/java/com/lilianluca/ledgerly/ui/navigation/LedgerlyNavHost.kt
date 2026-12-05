package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lilianluca.ledgerly.ui.accounts.AccountsScreen
import com.lilianluca.ledgerly.ui.addaccount.AddAccountScreen
import com.lilianluca.ledgerly.ui.transactionform.TransactionFormScreen
import com.lilianluca.ledgerly.ui.transactions.TransactionsScreen

// One fade for screens and the bottom bar (LedgerlyApp), so they change together.
// 700 ms is the Navigation default we had so far.
internal val ScreenFadeSpec = tween<Float>(durationMillis = 700)

@Composable
fun LedgerlyNavHost(
    navController: NavHostController,
    listBottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TransactionList,
        modifier = modifier,
        enterTransition = { fadeIn(ScreenFadeSpec) },
        exitTransition = { fadeOut(ScreenFadeSpec) },
        // By default, back shrinks the screen to 70 % (scaleOut). A plain cross-fade, the same
        // as for forward navigation, looks calmer; the back button works the same either way.
        predictivePopEnterTransition = { fadeIn() },
        predictivePopExitTransition = { fadeOut() }
    ) {
        composable<TransactionList> {
            Screen {
                TransactionsScreen(
                    onTransactionClick = { id -> navController.navigate(EditTransaction(id)) },
                    contentPadding = PaddingValues(bottom = listBottomPadding)
                )
            }
        }
        composable<AddTransaction> {
            Screen {
                TransactionFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
        // The same screen as AddTransaction; its ViewModel reads the id from the route.
        composable<EditTransaction> {
            Screen {
                TransactionFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }

        composable<AccountList> {
            Screen {
                AccountsScreen(
                    onNavigateToAdd = { navController.navigate(AddAccount) },
                    contentPadding = PaddingValues(bottom = listBottomPadding)
                )
            }
        }
        composable<AddAccount> {
            Screen {
                AddAccountScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    modifier = Modifier.navigationBarsPadding()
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
