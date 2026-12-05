package com.lilianluca.ledgerly.util

import android.text.format.DateFormat
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val czkFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("cs-CZ"))

// The typographic minus sign "−" (U+2212), as in the design, instead of the hyphen "-" that
// NumberFormat puts before negative amounts: it is as wide as "+" and lines up with digits.
const val MINUS_SIGN = '\u2212'

fun Long.toCzk(): String = czkFormat.format(BigDecimal.valueOf(this, 2)).replace('-', MINUS_SIGN)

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

// Short month for chart labels, e.g. "Dec" ("pro" in Czech).
fun YearMonth.toShortMonthName(): String =
    format(DateTimeFormatter.ofPattern("LLL", Locale.getDefault()))

// Day and month without the year, in the order the language uses, e.g. "Dec 4" or "4. 12.".
fun LocalDate.toDayMonthString(): String {
    val locale = Locale.getDefault()
    val pattern = DateFormat.getBestDateTimePattern(locale, "dMMM")
    return format(DateTimeFormatter.ofPattern(pattern, locale))
}
