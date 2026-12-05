package com.lilianluca.ledgerly

import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.lilianluca.ledgerly.ui.navigation.LedgerlyApp
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

class MainActivity : ComponentActivity() {
    // Set by the overview once its data is loaded; read by the start screen before each frame.
    private var isOverviewReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Before super.onCreate: it switches from the start theme to the app theme.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Keep the icon on screen until the overview can show real data, so there is no
        // half-empty frame in between. Only on a fresh start: a restored app may open on
        // another tab, where the overview would never report. The time limit is a safety net
        // so a failed load can never leave the app stuck on the icon.
        val start = SystemClock.uptimeMillis()
        splashScreen.setKeepOnScreenCondition {
            savedInstanceState == null &&
                !isOverviewReady &&
                SystemClock.uptimeMillis() - start < MAX_SPLASH_MILLIS
        }
        enableEdgeToEdge()
        // No translucent system scrim behind the 3-button bar; the app draws its own opaque
        // strip there (see NavigationBarBackground), so lists do not show through.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            LedgerlyTheme {
                LedgerlyApp(onOverviewReady = { isOverviewReady = true })
            }
        }
    }
}

private const val MAX_SPLASH_MILLIS = 2_000L
