package com.lilianluca.ledgerly.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

private val IncomeLight = Color(0xFF2E7D32)
private val IncomeDark = Color(0xFF81C784)

// Material has no "success" color, so income gets its own green that is readable in both themes.
val ColorScheme.income: Color
    get() = if (surface.luminance() < 0.5f) IncomeDark else IncomeLight
