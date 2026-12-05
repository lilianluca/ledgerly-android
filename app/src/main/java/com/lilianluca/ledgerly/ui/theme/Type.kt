package com.lilianluca.ledgerly.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.lilianluca.ledgerly.R

// manrope.ttf is a variable font: one file holds every weight, we only pick a point on its axis.
@OptIn(ExperimentalTextApi::class)
private fun manrope(weight: FontWeight) = Font(
    resId = R.font.manrope,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val Manrope = FontFamily(
    manrope(FontWeight.Normal),
    manrope(FontWeight.Medium),
    manrope(FontWeight.SemiBold),
    manrope(FontWeight.Bold),
    manrope(FontWeight.ExtraBold)
)

private val Default = Typography()

private fun TextStyle.manrope(weight: FontWeight? = null) =
    copy(fontFamily = Manrope, fontWeight = weight ?: fontWeight)

// Material's default sizes stay; only the font changes and headings get heavier, like the mockup.
val Typography = Typography(
    displayLarge = Default.displayLarge.manrope(FontWeight.ExtraBold),
    displayMedium = Default.displayMedium.manrope(FontWeight.ExtraBold),
    displaySmall = Default.displaySmall.manrope(FontWeight.ExtraBold),
    headlineLarge = Default.headlineLarge.manrope(FontWeight.ExtraBold),
    headlineMedium = Default.headlineMedium.manrope(FontWeight.ExtraBold),
    headlineSmall = Default.headlineSmall.manrope(FontWeight.Bold),
    titleLarge = Default.titleLarge.manrope(FontWeight.Bold),
    titleMedium = Default.titleMedium.manrope(FontWeight.Bold),
    titleSmall = Default.titleSmall.manrope(FontWeight.Bold),
    bodyLarge = Default.bodyLarge.manrope(),
    bodyMedium = Default.bodyMedium.manrope(),
    bodySmall = Default.bodySmall.manrope(),
    labelLarge = Default.labelLarge.manrope(FontWeight.Bold),
    labelMedium = Default.labelMedium.manrope(FontWeight.SemiBold),
    labelSmall = Default.labelSmall.manrope(FontWeight.SemiBold)
)
