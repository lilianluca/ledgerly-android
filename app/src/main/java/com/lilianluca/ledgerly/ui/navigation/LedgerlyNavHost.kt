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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.ui.accountform.AccountFormScreen
import com.lilianluca.ledgerly.ui.accounts.AccountsScreen
import com.lilianluca.ledgerly.ui.categories.CategoriesScreen
import com.lilianluca.ledgerly.ui.categoryform.CategoryFormScreen
import com.lilianluca.ledgerly.ui.profile.ProfileScreen
import com.lilianluca.ledgerly.ui.statistics.StatisticsScreen
import com.lilianluca.ledgerly.ui.transactionform.TransactionFormScreen
import com.lilianluca.ledgerly.ui.transactions.TransactionsScreen

// One fade for screens and the bottom bar (LedgerlyApp), so they change together.
// 700 ms is the Navigation default we had so far.
private const val DELETE_REQUEST_KEY = "delete_transaction_id"
private const val DELETE_ACCOUNT_REQUEST_KEY = "delete_account_id"
private const val DELETE_CATEGORY_REQUEST_KEY = "delete_category_id"

internal val ScreenFadeSpec = tween<Float>(durationMillis = 700)

@Composable
fun LedgerlyNavHost(
    navController: NavHostController,
    listBottomPadding: Dp,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    // Called when the overview has its data, so the start screen can go away.
    onOverviewReady: () -> Unit = {}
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
        composable<TransactionList> { entry ->
            // The edit form returns "delete this id" through this entry's SavedStateHandle,
            // the usual way to pass a result back to the previous screen.
            val deleteRequest by entry.savedStateHandle
                .getStateFlow<Long?>(DELETE_REQUEST_KEY, null)
                .collectAsStateWithLifecycle()
            Screen {
                TransactionsScreen(
                    onTransactionClick = { id -> navController.navigate(EditTransaction(id)) },
                    deleteRequest = deleteRequest,
                    onDeleteRequestHandled = { entry.savedStateHandle[DELETE_REQUEST_KEY] = null },
                    snackbarHostState = snackbarHostState,
                    onLoaded = onOverviewReady,
                    contentPadding = PaddingValues(bottom = listBottomPadding)
                )
            }
        }
        composable<AddTransaction> {
            Screen {
                TransactionFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    // A new transaction has nothing to delete; the form shows no delete button.
                    onDelete = {},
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
                    onDelete = { id ->
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            DELETE_REQUEST_KEY,
                            id
                        )
                        navController.popBackStack()
                    },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }

        composable<Statistics> {
            Screen {
                StatisticsScreen(contentPadding = PaddingValues(bottom = listBottomPadding))
            }
        }
        composable<Profile> {
            Screen {
                ProfileScreen(
                    onCategoriesClick = { navController.navigate(CategoryList) },
                    contentPadding = PaddingValues(bottom = listBottomPadding)
                )
            }
        }
        composable<CategoryList> { entry ->
            // The same result passing as for deleted transactions and accounts.
            val removeRequest by entry.savedStateHandle
                .getStateFlow<Long?>(DELETE_CATEGORY_REQUEST_KEY, null)
                .collectAsStateWithLifecycle()
            Screen {
                CategoriesScreen(
                    onBack = { navController.popBackStack() },
                    onAdd = { type ->
                        navController.navigate(AddCategory(isIncome = type == CategoryType.INCOME))
                    },
                    onCategoryClick = { id -> navController.navigate(EditCategory(id)) },
                    removeRequest = removeRequest,
                    onRemoveRequestHandled = {
                        entry.savedStateHandle[DELETE_CATEGORY_REQUEST_KEY] = null
                    },
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
        composable<AddCategory> {
            Screen {
                CategoryFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    // A new category has nothing to delete; the form shows no delete button.
                    onDelete = {},
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
        // The same screen as AddCategory; its ViewModel reads the id from the route.
        composable<EditCategory> {
            Screen {
                CategoryFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    onDelete = { id ->
                        navController.previousBackStackEntry?.savedStateHandle
                            ?.set(DELETE_CATEGORY_REQUEST_KEY, id)
                        navController.popBackStack()
                    },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
        composable<AccountList> { entry ->
            // The same result passing as for deleted transactions above.
            val removeRequest by entry.savedStateHandle
                .getStateFlow<Long?>(DELETE_ACCOUNT_REQUEST_KEY, null)
                .collectAsStateWithLifecycle()
            Screen {
                AccountsScreen(
                    onNavigateToAdd = { navController.navigate(AddAccount) },
                    onAccountClick = { id -> navController.navigate(EditAccount(id)) },
                    removeRequest = removeRequest,
                    onRemoveRequestHandled = {
                        entry.savedStateHandle[DELETE_ACCOUNT_REQUEST_KEY] = null
                    },
                    snackbarHostState = snackbarHostState,
                    contentPadding = PaddingValues(bottom = listBottomPadding)
                )
            }
        }
        composable<AddAccount> {
            Screen {
                AccountFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    // A new account has nothing to delete; the form shows no delete button.
                    onDelete = {},
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
        // The same screen as AddAccount; its ViewModel reads the id from the route.
        composable<EditAccount> {
            Screen {
                AccountFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    onDelete = { id ->
                        navController.previousBackStackEntry?.savedStateHandle
                            ?.set(DELETE_ACCOUNT_REQUEST_KEY, id)
                        navController.popBackStack()
                    },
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
