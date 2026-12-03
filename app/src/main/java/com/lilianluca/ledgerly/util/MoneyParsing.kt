package com.lilianluca.ledgerly.util

fun String.toCentsOrNull(): Long? {
    val value = trim().replace(",", ".").toBigDecimalOrNull() ?: return null
    return try {
        value.movePointRight(2).longValueExact()
    } catch (e: ArithmeticException) {
        null
    }
}
