package com.lilianluca.ledgerly.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val czkFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("cs-CZ"))

fun Long.toCzk(): String = czkFormat.format(BigDecimal.valueOf(this, 2))

// "Pátek 4. prosince 2026" / "Friday, December 4, 2026"; FULL starts with a lowercase day in Czech.
fun LocalDate.toLongDisplayString(): String {
    val locale = Locale.getDefault()
    return format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
        .replaceFirstChar { it.titlecase(locale) }
}

// "Prosinec 2026" / "December 2026"; LLLL is the stand-alone month name (nominative in Czech).
fun YearMonth.toDisplayString(): String {
    val locale = Locale.getDefault()
    return format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
        .replaceFirstChar { it.titlecase(locale) }
}
