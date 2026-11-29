package com.lilianluca.ledgerly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.lilianluca.ledgerly.ui.expenses.ExpensesScreen
import com.lilianluca.ledgerly.ui.theme.LedgerlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LedgerlyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExpensesScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
