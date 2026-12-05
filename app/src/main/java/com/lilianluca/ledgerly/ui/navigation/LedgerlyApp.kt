package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun LedgerlyApp(onOverviewReady: () -> Unit = {}) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    // null on forms, so the bar is shown only on the top-level screens
    val selected = TopLevelDestination.entries.find { destination ->
        backStackEntry?.destination?.hasRoute(destination.route::class) == true
    }
    // While the bar fades out on a form, selected is already null; the bar keeps showing
    // the last tab, so it does not lose its highlight in the middle of the animation.
    var lastSelected by remember { mutableStateOf(TopLevelDestination.OVERVIEW) }
    SideEffect {
        if (selected != null) lastSelected = selected
    }

    // Owned here, so the snackbar is laid out by the Scaffold above the bottom bar.
    val snackbarHostState = remember { SnackbarHostState() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { FadingSnackbarHost(snackbarHostState) },
            bottomBar = {
                // The same fade as the screens in LedgerlyNavHost, so the bar goes with them.
                AnimatedVisibility(
                    visible = selected != null,
                    enter = fadeIn(ScreenFadeSpec),
                    exit = fadeOut(ScreenFadeSpec)
                ) {
                    LedgerlyBottomBar(
                        selected = selected ?: lastSelected,
                        onNavigate = navController::navigateToTopLevel,
                        onAdd = { navController.navigate(AddTransaction) }
                    )
                }
            }
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            LedgerlyNavHost(
                navController = navController,
                // No bottom padding here: lists scroll under the floating bar and add it inside
                // themselves, so the card is not cut off by a straight edge above the bar.
                listBottomPadding = innerPadding.calculateBottomPadding(),
                snackbarHostState = snackbarHostState,
                onOverviewReady = onOverviewReady,
                modifier = Modifier
                    .padding(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        top = innerPadding.calculateTopPadding(),
                        end = innerPadding.calculateEndPadding(layoutDirection)
                    )
                    // Bottom is not consumed: forms pad themselves by the system bar only
                    // (navigationBarsPadding), so they do not jump when the fading bar is gone.
                    .consumeWindowInsets(
                        PaddingValues(
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            top = innerPadding.calculateTopPadding(),
                            end = innerPadding.calculateEndPadding(layoutDirection)
                        )
                    )
            )
        }
        NavigationBarBackground(modifier = Modifier.align(Alignment.BottomCenter))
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

// An opaque strip behind the system buttons, so scrolled content does not show through them.
// tappableElement is the area with tappable system buttons: the whole bar with 3-button
// navigation, zero with gesture navigation (there content may stay under the gesture handle).
@Composable
private fun NavigationBarBackground(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsBottomHeight(WindowInsets.tappableElement)
            .background(MaterialTheme.colorScheme.background)
    )
}
