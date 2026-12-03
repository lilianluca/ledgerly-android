package com.lilianluca.ledgerly.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val czkFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("cs-CZ"))

fun Long.toCzk(): String = czkFormat.format(BigDecimal.valueOf(this, 2))

fun LocalDate.toDisplayString(): String =
    format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
