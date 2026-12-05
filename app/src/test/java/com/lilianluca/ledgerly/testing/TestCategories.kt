package com.lilianluca.ledgerly.testing

import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType

object TestCategories {
    val groceries =
        Category(
            1,
            CategoryType.EXPENSE,
            null,
            "GROCERIES",
            CategoryIcon.CART,
            CategoryColor.ORANGE,
            isEssential = true
        )
    val housing =
        Category(
            3,
            CategoryType.EXPENSE,
            null,
            "HOUSING",
            CategoryIcon.HOUSE,
            CategoryColor.VIOLET,
            isEssential = true
        )
    val transport =
        Category(
            4,
            CategoryType.EXPENSE,
            null,
            "TRANSPORT",
            CategoryIcon.BUS,
            CategoryColor.BLUE,
            isEssential = true
        )
    val entertainment =
        Category(
            9,
            CategoryType.EXPENSE,
            null,
            "ENTERTAINMENT",
            CategoryIcon.FILM,
            CategoryColor.PINK,
            isEssential = false
        )
    val work =
        Category(
            13,
            CategoryType.INCOME,
            null,
            "WORK",
            CategoryIcon.BRIEFCASE,
            CategoryColor.GREEN,
            isEssential = false
        )
    val family =
        Category(
            14,
            CategoryType.INCOME,
            null,
            "FAMILY",
            CategoryIcon.USERS,
            CategoryColor.VIOLET,
            isEssential = false
        )
}
