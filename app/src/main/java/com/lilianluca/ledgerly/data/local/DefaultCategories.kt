package com.lilianluca.ledgerly.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryColor.AMBER
import com.lilianluca.ledgerly.model.CategoryColor.BLUE
import com.lilianluca.ledgerly.model.CategoryColor.CYAN
import com.lilianluca.ledgerly.model.CategoryColor.GRAY
import com.lilianluca.ledgerly.model.CategoryColor.GREEN
import com.lilianluca.ledgerly.model.CategoryColor.ORANGE
import com.lilianluca.ledgerly.model.CategoryColor.PINK
import com.lilianluca.ledgerly.model.CategoryColor.RED
import com.lilianluca.ledgerly.model.CategoryColor.TEAL
import com.lilianluca.ledgerly.model.CategoryColor.VIOLET
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.model.CategoryType.EXPENSE
import com.lilianluca.ledgerly.model.CategoryType.INCOME

// A category every new database starts with. The id is fixed, so the migration from the old
// five categories can point transactions at the right rows.
data class DefaultCategory(
    val id: Long,
    val key: String,
    val type: CategoryType,
    val icon: CategoryIcon,
    val color: CategoryColor,
    val isEssential: Boolean = false
)

val DEFAULT_CATEGORIES = listOf(
    DefaultCategory(1, "GROCERIES", EXPENSE, CategoryIcon.CART, ORANGE, isEssential = true),
    DefaultCategory(2, "RESTAURANTS", EXPENSE, CategoryIcon.CUP, AMBER),
    DefaultCategory(3, "HOUSING", EXPENSE, CategoryIcon.HOUSE, VIOLET, isEssential = true),
    DefaultCategory(4, "TRANSPORT", EXPENSE, CategoryIcon.BUS, BLUE, isEssential = true),
    DefaultCategory(5, "HOUSEHOLD", EXPENSE, CategoryIcon.SPARKLE, CYAN, isEssential = true),
    DefaultCategory(6, "HEALTH", EXPENSE, CategoryIcon.HEART, RED, isEssential = true),
    DefaultCategory(7, "SUBSCRIPTIONS", EXPENSE, CategoryIcon.REPEAT, TEAL),
    DefaultCategory(8, "EDUCATION", EXPENSE, CategoryIcon.BOOK, BLUE, isEssential = true),
    DefaultCategory(9, "ENTERTAINMENT", EXPENSE, CategoryIcon.FILM, PINK),
    DefaultCategory(10, "GIFTS", EXPENSE, CategoryIcon.GIFT, PINK),
    DefaultCategory(11, "PETS", EXPENSE, CategoryIcon.PAW, AMBER, isEssential = true),
    DefaultCategory(12, "OTHER", EXPENSE, CategoryIcon.DOTS, GRAY),
    DefaultCategory(13, "WORK", INCOME, CategoryIcon.BRIEFCASE, GREEN),
    DefaultCategory(14, "FAMILY", INCOME, CategoryIcon.USERS, VIOLET),
    DefaultCategory(15, "SCHOLARSHIP", INCOME, CategoryIcon.CAP, BLUE),
    DefaultCategory(16, "INTEREST", INCOME, CategoryIcon.PERCENT, TEAL),
    DefaultCategory(17, "CASHBACK", INCOME, CategoryIcon.COINS, AMBER),
    DefaultCategory(18, "OTHER_INCOME", INCOME, CategoryIcon.PLUS, GRAY)
)

// Plain SQL rather than the DAO: it runs inside a migration or onCreate, where the DAO is not
// available yet, and it must write exactly these ids.
fun SupportSQLiteDatabase.insertDefaultCategories() {
    DEFAULT_CATEGORIES.forEach { category ->
        execSQL(
            """
            INSERT INTO categories (id, type, name, default_key, icon, color, is_essential, is_archived)
            VALUES (?, ?, NULL, ?, ?, ?, ?, 0)
            """.trimIndent(),
            arrayOf<Any>(
                category.id,
                category.type.name,
                category.key,
                category.icon.name,
                category.color.name,
                if (category.isEssential) 1 else 0
            )
        )
    }
}
