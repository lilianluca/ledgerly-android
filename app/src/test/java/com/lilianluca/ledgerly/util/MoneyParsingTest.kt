package com.lilianluca.ledgerly.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyParsingTest {
    @Test
    fun toAmountInput_dropsTrailingZerosAndUsesSeparator() {
        assertEquals("150", 15000L.toAmountInput(decimalSeparator = ','))
        assertEquals("1234,5", 123450L.toAmountInput(decimalSeparator = ','))
        assertEquals("0,05", 5L.toAmountInput(decimalSeparator = ','))
        assertEquals("19.99", 1999L.toAmountInput(decimalSeparator = '.'))
    }

    @Test
    fun toAmountInput_readsBackToSameCents() {
        listOf(1L, 99L, 100L, 15990L, 4500000L).forEach { cents ->
            assertEquals(cents, cents.toAmountInput(decimalSeparator = ',').toCentsOrNull())
        }
    }
}
