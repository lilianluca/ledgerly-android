package com.lilianluca.ledgerly

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lilianluca.ledgerly.ui.navigation.LedgerlyApp
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // No translucent system scrim behind the 3-button bar; the app draws its own opaque
        // strip there (see NavigationBarBackground), so lists do not show through.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            LedgerlyTheme {
                LedgerlyApp()
            }
        }
    }
}
