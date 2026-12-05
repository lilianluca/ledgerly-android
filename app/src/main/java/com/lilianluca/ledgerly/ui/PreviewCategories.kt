package com.lilianluca.ledgerly.ui

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType

// Sample categories for @Preview functions only (named, so previews need no translations).
object PreviewCategories {
    val groceries =
        Category(
            1,
            CategoryType.EXPENSE,
            "Groceries",
            null,
            CategoryIcon.CART,
            CategoryColor.ORANGE,
            isEssential = true
        )
    val restaurants =
        Category(
            2,
            CategoryType.EXPENSE,
            "Restaurants",
            null,
            CategoryIcon.CUP,
            CategoryColor.AMBER,
            isEssential = false
        )
    val housing =
        Category(
            3,
            CategoryType.EXPENSE,
            "Housing",
            null,
            CategoryIcon.HOUSE,
            CategoryColor.VIOLET,
            isEssential = true
        )
    val transport =
        Category(
            4,
            CategoryType.EXPENSE,
            "Transport",
            null,
            CategoryIcon.BUS,
            CategoryColor.BLUE,
            isEssential = true
        )
    val entertainment =
        Category(
            9,
            CategoryType.EXPENSE,
            "Entertainment",
            null,
            CategoryIcon.FILM,
            CategoryColor.PINK,
            isEssential = false
        )
    val gifts =
        Category(
            10,
            CategoryType.EXPENSE,
            "Gifts",
            null,
            CategoryIcon.GIFT,
            CategoryColor.PINK,
            isEssential = false
        )
    val work =
        Category(
            13,
            CategoryType.INCOME,
            "Work",
            null,
            CategoryIcon.BRIEFCASE,
            CategoryColor.GREEN,
            isEssential = false
        )
    val family =
        Category(
            14,
            CategoryType.INCOME,
            "From parents",
            null,
            CategoryIcon.USERS,
            CategoryColor.VIOLET,
            isEssential = false
        )

    val expenses = listOf(groceries, restaurants, housing, transport, entertainment, gifts)
    val all = expenses + listOf(work, family)
}
