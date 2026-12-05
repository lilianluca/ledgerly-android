package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lilianluca.ledgerly.ui.accounts.AccountsScreen
import com.lilianluca.ledgerly.ui.addaccount.AddAccountScreen
import com.lilianluca.ledgerly.ui.addtransaction.AddTransactionScreen
import com.lilianluca.ledgerly.ui.transactions.TransactionsScreen

@Composable
fun LedgerlyNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = TransactionList,
        modifier = modifier
    ) {
        composable<TransactionList> {
            TransactionsScreen(
                onNavigateToAdd = { navController.navigate(AddTransaction) },
                onNavigateToAccounts = { navController.navigate(AccountList) }
            )
        }
        composable<AddTransaction> {
            AddTransactionScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable<AccountList> {
            AccountsScreen(
                onBack = { navController.popBackStack() },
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
