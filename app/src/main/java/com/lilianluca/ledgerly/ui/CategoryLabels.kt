package com.lilianluca.ledgerly.ui

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.R
import com.lilianluca.ledgerly.model.Category

val Category.labelRes: Int
    @StringRes get() = when (this) {
        Category.FOOD -> R.string.category_food
        Category.TRANSPORT -> R.string.category_transport
        Category.HOUSING -> R.string.category_housing
        Category.ENTERTAINMENT -> R.string.category_entertainment
        Category.OTHER -> R.string.category_other
    }
