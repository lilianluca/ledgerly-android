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

// e.g. "Friday, December 4, 2026"; in some languages (Czech) FULL starts with a lowercase day.
fun LocalDate.toLongDisplayString(): String {
    val locale = Locale.getDefault()
    return format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale))
        .replaceFirstChar { it.titlecase(locale) }
}

// e.g. "Dec 3, 2026"; short enough for a button.
fun LocalDate.toShortDisplayString(): String =
    format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))

// e.g. "December 2026"; LLLL is the stand-alone month name (nominative in Czech).
fun YearMonth.toDisplayString(): String {
    val locale = Locale.getDefault()
    return format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
        .replaceFirstChar { it.titlecase(locale) }
}

// Just the month, e.g. "November" ("listopad" in Czech, stand-alone and lowercase as Czech writes it).
fun YearMonth.toMonthName(): String =
    format(DateTimeFormatter.ofPattern("LLLL", Locale.getDefault()))
