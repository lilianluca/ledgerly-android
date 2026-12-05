package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun LedgerlyApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    // null on forms, so the bar is shown only on the top-level screens
    val selected = TopLevelDestination.entries.find { destination ->
        backStackEntry?.destination?.hasRoute(destination.route::class) == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (selected != null) {
                LedgerlyBottomBar(
                    selected = selected,
                    onNavigate = navController::navigateToTopLevel,
                    onAdd = { navController.navigate(AddTransaction) }
                )
            }
        }
    ) { innerPadding ->
        LedgerlyNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}

private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        // Keep only the start screen below, so tapping tabs does not pile up the back stack
        // and system Back from Accounts returns to Overview.
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
