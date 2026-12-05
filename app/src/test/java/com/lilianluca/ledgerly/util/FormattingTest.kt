package com.lilianluca.ledgerly.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattingTest {
    @Test
    fun toCzk_negativeUsesMinusSignNotHyphen() {
        val text = (-1_300_000L).toCzk()

        assertTrue(text.startsWith(MINUS_SIGN))
        assertFalse(text.contains('-'))
    }

    @Test
    fun toCzk_positiveHasNoSign() {
        val text = 1_300_000L.toCzk()

        assertFalse(text.contains(MINUS_SIGN))
        assertFalse(text.contains('-'))
    }
}
