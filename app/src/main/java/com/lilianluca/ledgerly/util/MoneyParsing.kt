package com.lilianluca.ledgerly.util

import java.math.BigDecimal
import java.text.DecimalFormatSymbols

fun String.toCentsOrNull(): Long? {
    val value = trim().replace(",", ".").toBigDecimalOrNull() ?: return null
    return try {
        value.movePointRight(2).longValueExact()
    } catch (e: ArithmeticException) {
        null
    }
}

// The other direction, for editing: 15000 -> "150", 123450 -> "1234,5". No thousands separator
// and no trailing zeros, so the text is short and toCentsOrNull reads it back unchanged.
fun Long.toAmountInput(
    decimalSeparator: Char = DecimalFormatSymbols.getInstance().decimalSeparator
): String = BigDecimal.valueOf(this, 2)
    .stripTrailingZeros()
    .toPlainString()
    .replace('.', decimalSeparator)
