package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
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
        modifier = modifier
    ) {
        composable<TransactionList> {
            TransactionsScreen(contentPadding = PaddingValues(bottom = bottomPadding))
        }
        composable<AddTransaction> {
            AddTransactionScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                modifier = Modifier.padding(bottom = bottomPadding)
            )
        }
        composable<AccountList> {
            AccountsScreen(
                onNavigateToAdd = { navController.navigate(AddAccount) },
                contentPadding = PaddingValues(bottom = bottomPadding)
            )
        }
        composable<AddAccount> {
            AddAccountScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                modifier = Modifier.padding(bottom = bottomPadding)
            )
        }
    }
}
