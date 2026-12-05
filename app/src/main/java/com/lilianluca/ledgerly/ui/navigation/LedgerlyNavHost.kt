package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lilianluca.ledgerly.ui.accounts.AccountsScreen
import com.lilianluca.ledgerly.ui.addaccount.AddAccountScreen
import com.lilianluca.ledgerly.ui.addtransaction.AddTransactionScreen
import com.lilianluca.ledgerly.ui.transactions.TransactionsScreen

@Composable
fun LedgerlyNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = TransactionList,
        modifier = modifier
    ) {
        composable<TransactionList> {
            TransactionsScreen()
        }
        composable<AddTransaction> {
            AddTransactionScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable<AccountList> {
            AccountsScreen(
                onNavigateToAdd = { navController.navigate(AddAccount) }
            )
        }
        composable<AddAccount> {
            AddAccountScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
