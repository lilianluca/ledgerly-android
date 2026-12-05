package com.lilianluca.ledgerly.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay

// Like Material's SnackbarHost, but with the same slow fade as the screens (ScreenFadeSpec).
// SnackbarHost has its animation built in, so this replaces it and does the host's other jobs:
// dismissing the snackbar after its duration and telling TalkBack about it.
@Composable
fun FadingSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val current = hostState.currentSnackbarData
    // While the snackbar fades out, currentSnackbarData is already null; the last one is kept
    // so there is still something to draw.
    var last by remember { mutableStateOf<SnackbarData?>(null) }
    SideEffect {
        if (current != null) last = current
    }
    val shown = current ?: last

    val accessibilityManager = LocalAccessibilityManager.current
    LaunchedEffect(current) {
        if (current == null) return@LaunchedEffect
        val millis = when (current.visuals.duration) {
            SnackbarDuration.Short -> 4_000L
            SnackbarDuration.Long -> 10_000L
            SnackbarDuration.Indefinite -> return@LaunchedEffect
        }
        // People using TalkBack can ask for longer timeouts in the system settings.
        val timeout = accessibilityManager?.calculateRecommendedTimeoutMillis(
            originalTimeoutMillis = millis,
            containsIcons = true,
            containsText = true,
            containsControls = current.visuals.actionLabel != null
        ) ?: millis
        delay(timeout)
        current.dismiss()
    }

    AnimatedVisibility(
        visible = current != null,
        enter = fadeIn(ScreenFadeSpec),
        exit = fadeOut(ScreenFadeSpec),
        modifier = modifier
    ) {
        if (shown != null) {
            Snackbar(
                snackbarData = shown,
                modifier = Modifier.semantics {
                    // TalkBack reads the message when it appears, without moving the focus.
                    liveRegion = LiveRegionMode.Polite
                    dismiss {
                        shown.dismiss()
                        true
                    }
                }
            )
        }
    }
}
