package com.lilianluca.ledgerly.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon

// How a category is drawn: its icon in its color, from the fixed sets in CategoryStyle.kt (model).
val Category.tileStyle: TileStyle
    get() = tileStyleOf(icon, color)

val CategoryIcon.drawableRes: Int
    @DrawableRes get() = when (this) {
        CategoryIcon.CART -> R.drawable.ic_category_food
        CategoryIcon.CUP -> R.drawable.ic_category_cup
        CategoryIcon.HOUSE -> R.drawable.ic_category_housing
        CategoryIcon.BUS -> R.drawable.ic_category_transport
        CategoryIcon.SPARKLE -> R.drawable.ic_category_sparkle
        CategoryIcon.HEART -> R.drawable.ic_category_heart
        CategoryIcon.REPEAT -> R.drawable.ic_category_repeat
        CategoryIcon.BOOK -> R.drawable.ic_category_book
        CategoryIcon.FILM -> R.drawable.ic_category_entertainment
        CategoryIcon.GIFT -> R.drawable.ic_category_gift
        CategoryIcon.PAW -> R.drawable.ic_category_paw
        CategoryIcon.DOTS -> R.drawable.ic_category_other
        CategoryIcon.PHONE -> R.drawable.ic_category_phone
        CategoryIcon.SHIRT -> R.drawable.ic_category_shirt
        CategoryIcon.DUMBBELL -> R.drawable.ic_category_dumbbell
        CategoryIcon.MONITOR -> R.drawable.ic_category_monitor
        CategoryIcon.PLANE -> R.drawable.ic_category_plane
        CategoryIcon.BRIEFCASE -> R.drawable.ic_category_briefcase
        CategoryIcon.USERS -> R.drawable.ic_category_users
        CategoryIcon.CAP -> R.drawable.ic_category_cap
        CategoryIcon.PERCENT -> R.drawable.ic_category_percent
        CategoryIcon.COINS -> R.drawable.ic_category_coins
        CategoryIcon.PLUS -> R.drawable.ic_category_plus
    }

// Pastel container + strong content, for the light and the dark theme; the same pairs as the
// account and type tiles, so all tiles in a list look like one set.
data class CategoryColors(
    val lightContainer: Color,
    val lightContent: Color,
    val darkContainer: Color,
    val darkContent: Color
)

val CategoryColor.colors: CategoryColors
    get() = when (this) {
        CategoryColor.ORANGE -> CategoryColors(
            Color(0xFFFFEDD5),
            Color(0xFFC2410C),
            Color(0xFF3A2614),
            Color(0xFFFDBA74)
        )
        CategoryColor.AMBER -> CategoryColors(
            Color(0xFFFEF3C7),
            Color(0xFFB45309),
            Color(0xFF3A2E0F),
            Color(0xFFFCD34D)
        )
        CategoryColor.GREEN -> CategoryColors(
            Color(0xFFDCFCE7),
            Color(0xFF15803D),
            Color(0xFF123222),
            Color(0xFF86EFAC)
        )
        CategoryColor.TEAL -> CategoryColors(
            Color(0xFFCCFBF1),
            Color(0xFF0F766E),
            Color(0xFF0F2E2B),
            Color(0xFF5EEAD4)
        )
        CategoryColor.CYAN -> CategoryColors(
            Color(0xFFCFFAFE),
            Color(0xFF0E7490),
            Color(0xFF0F2C33),
            Color(0xFF67E8F9)
        )
        CategoryColor.BLUE -> CategoryColors(
            Color(0xFFDBEAFE),
            Color(0xFF1D4ED8),
            Color(0xFF13294A),
            Color(0xFF93C5FD)
        )
        CategoryColor.VIOLET -> CategoryColors(
            Color(0xFFEDE9FE),
            Color(0xFF6D28D9),
            Color(0xFF2A1F4A),
            Color(0xFFC4B5FD)
        )
        CategoryColor.PINK -> CategoryColors(
            Color(0xFFFCE7F3),
            Color(0xFFBE185D),
            Color(0xFF3D1830),
            Color(0xFFF9A8D4)
        )
        CategoryColor.RED -> CategoryColors(
            Color(0xFFFEE2E2),
            Color(0xFFB91C1C),
            Color(0xFF3F1A1A),
            Color(0xFFFCA5A5)
        )
        CategoryColor.GRAY -> CategoryColors(
            Color(0xFFE9E9EF),
            Color(0xFF374151),
            Color(0xFF2A2A33),
            Color(0xFFD1D5DB)
        )
    }

// The color's name for TalkBack in the color picker.
val CategoryColor.labelRes: Int
    @StringRes get() = when (this) {
        CategoryColor.ORANGE -> R.string.category_color_orange
        CategoryColor.AMBER -> R.string.category_color_amber
        CategoryColor.GREEN -> R.string.category_color_green
        CategoryColor.TEAL -> R.string.category_color_teal
        CategoryColor.CYAN -> R.string.category_color_cyan
        CategoryColor.BLUE -> R.string.category_color_blue
        CategoryColor.VIOLET -> R.string.category_color_violet
        CategoryColor.PINK -> R.string.category_color_pink
        CategoryColor.RED -> R.string.category_color_red
        CategoryColor.GRAY -> R.string.category_color_gray
    }

// A style from an icon and a color, for a category that is not saved yet (the form preview).
fun tileStyleOf(icon: CategoryIcon, color: CategoryColor): TileStyle {
    val colors = color.colors
    return TileStyle(
        iconRes = icon.drawableRes,
        lightContainer = colors.lightContainer,
        lightContent = colors.lightContent,
        darkContainer = colors.darkContainer,
        darkContent = colors.darkContent
    )
}
