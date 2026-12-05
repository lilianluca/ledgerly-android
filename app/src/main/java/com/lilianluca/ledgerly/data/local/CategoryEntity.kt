package com.lilianluca.ledgerly.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: CategoryType,
    // A category the user created has a name; a default one has none and a defaultKey instead,
    // so the app shows its name translated (Groceries / Potraviny) from strings.xml.
    val name: String?,
    @ColumnInfo(name = "default_key") val defaultKey: String?,
    val icon: CategoryIcon,
    val color: CategoryColor,
    // Needs vs wants: statistics show how much of the spending was not essential.
    @ColumnInfo(name = "is_essential") val isEssential: Boolean,
    // A category with transactions is archived instead of deleted, like an account.
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false
)
