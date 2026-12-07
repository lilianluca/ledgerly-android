package com.lilianluca.ledgerly.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Light theme
val IndigoLight = Color(0xFF4F46E5)
val OnIndigoLight = Color(0xFFFFFFFF)
val IndigoContainerLight = Color(0xFFE0E7FF)
val OnIndigoContainerLight = Color(0xFF1E1B4B)
val SecondaryLight = Color(0xFF5B5891)
val SecondaryContainerLight = Color(0xFFE4E2F7)
val OnSecondaryContainerLight = Color(0xFF1E1B4B)
val TealLight = Color(0xFF0F766E)
val TealContainerLight = Color(0xFFCCF0EA)
val OnTealContainerLight = Color(0xFF00201C)
val BackgroundLight = Color(0xFFF4F3FA)
val OnBackgroundLight = Color(0xFF17152B)
val OnSurfaceVariantLight = Color(0xFF5E5B73)
val OutlineLight = Color(0xFF79768F)
val OutlineVariantLight = Color(0xFFD6D3E6)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFFFFFFF)
val SurfaceContainerLight = Color(0xFFEFEEF8)
val SurfaceContainerHighLight = Color(0xFFE9E8F4)
val SurfaceContainerHighestLight = Color(0xFFE3E1F0)

// Dark theme
val IndigoDark = Color(0xFFB4B0FF)
val OnIndigoDark = Color(0xFF221C78)
val IndigoContainerDark = Color(0xFF3A33B0)
val OnIndigoContainerDark = Color(0xFFE2E0FF)
val SecondaryDark = Color(0xFFC4C1E8)
val OnSecondaryDark = Color(0xFF2D2A4A)
val SecondaryContainerDark = Color(0xFF3C3958)
val OnSecondaryContainerDark = Color(0xFFE4E1FF)
val TealDark = Color(0xFF5EC4B6)
val OnTealDark = Color(0xFF00201C)
val TealContainerDark = Color(0xFF0B4F49)
val OnTealContainerDark = Color(0xFFB6F0E6)
val BackgroundDark = Color(0xFF100F1A)
val OnBackgroundDark = Color(0xFFF1F0FA)
val OnSurfaceVariantDark = Color(0xFFA9A6BF)
val OutlineDark = Color(0xFF8E8AA8)
val OutlineVariantDark = Color(0xFF3C3958)
val SurfaceContainerLowestDark = Color(0xFF0B0A13)
val SurfaceContainerLowDark = Color(0xFF1C1A2B)
val SurfaceContainerDark = Color(0xFF211F33)
val SurfaceContainerHighDark = Color(0xFF2A2740)
val SurfaceContainerHighestDark = Color(0xFF322F4C)

private val IncomeLight = Color(0xFF15803D)
private val IncomeDark = Color(0xFF4ADE80)
private val EssentialLight = Color(0xFFB3AFCB)
private val EssentialDark = Color(0xFF5A5675)
private val InvestmentLight = Color(0xFFB45309)
private val InvestmentDark = Color(0xFFFCD34D)

// Our colors that Material has no role for pick their light or dark variant by this.
val ColorScheme.isDark: Boolean
    get() = surface.luminance() < 0.5f

// Material has no "success" color, so income gets its own green that is readable in both themes.
val ColorScheme.income: Color
    get() = if (isDark) IncomeDark else IncomeLight

// Essential spending in the savings donut: a quiet gray-violet, so the discretionary part
// (in primary) is the one that stands out.
val ColorScheme.essential: Color
    get() = if (isDark) EssentialDark else EssentialLight

// Investments in the savings donut: the amber of the investment chip and tile.
val ColorScheme.investment: Color
    get() = if (isDark) InvestmentDark else InvestmentLight
