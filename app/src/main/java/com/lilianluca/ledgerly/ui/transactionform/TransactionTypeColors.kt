package com.lilianluca.ledgerly.ui.transactionform

import androidx.compose.ui.graphics.Color
import com.lilianluca.ledgerly.model.TransactionType

// The form is colored by the chosen type. Saturated like the account cards,
// so one variant with white text works in both themes.
val TransactionType.formColor: Color
    get() = when (this) {
        TransactionType.EXPENSE -> Color(0xFF4F46E5)
        TransactionType.INCOME -> Color(0xFF15803D)
        TransactionType.TRANSFER -> Color(0xFF475569)
        // Money comes in, so the same green as income.
        TransactionType.REFUND -> Color(0xFF15803D)
        // Amber, apart from the indigo expense, green income and slate transfer.
        TransactionType.INVESTMENT -> Color(0xFFB45309)
    }

val OnFormColor = Color.White
