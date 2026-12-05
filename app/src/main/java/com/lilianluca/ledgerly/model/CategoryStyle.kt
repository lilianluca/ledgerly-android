package com.lilianluca.ledgerly.model

// The look of a category: one icon and one color from fixed sets drawn by the app. The
// database stores only their names, so the user picks from these instead of drawing their own.
enum class CategoryIcon {
    CART,
    CUP,
    HOUSE,
    BUS,
    SPARKLE,
    HEART,
    REPEAT,
    BOOK,
    FILM,
    GIFT,
    PAW,
    DOTS,
    PHONE,
    SHIRT,
    DUMBBELL,
    MONITOR,
    PLANE,
    BRIEFCASE,
    USERS,
    CAP,
    PERCENT,
    COINS,
    PLUS
}

enum class CategoryColor {
    ORANGE,
    AMBER,
    GREEN,
    TEAL,
    CYAN,
    BLUE,
    VIOLET,
    PINK,
    RED,
    GRAY
}

// Whether a category is for expenses or for income; a transfer has no category.
enum class CategoryType {
    EXPENSE,
    INCOME
}
