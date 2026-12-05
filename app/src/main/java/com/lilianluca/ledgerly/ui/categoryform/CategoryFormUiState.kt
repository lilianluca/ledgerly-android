package com.lilianluca.ledgerly.ui.categoryform

import androidx.annotation.StringRes
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType

data class CategoryFormUiState(
    // Null for a new category; the id of the category being edited otherwise.
    val editingId: Long? = null,
    // Chosen by the tab the form was opened from; fixed once the category exists.
    val type: CategoryType = CategoryType.EXPENSE,
    // Set for a default category; its name is then translated, not stored.
    val defaultKey: String? = null,
    // null = an untouched default category: the field shows the translated name, and saving
    // keeps it translated. Typing into the field turns it into the user's own name.
    val name: String? = "",
    val icon: CategoryIcon = CategoryIcon.DOTS,
    val color: CategoryColor = CategoryColor.VIOLET,
    val isEssential: Boolean = false,
    val isArchived: Boolean = false,
    // How many transactions use the category: shown in the preview, and it decides whether
    // the trash deletes or archives.
    val transactionCount: Int = 0,
    // False for the last active category of its type: without it, a new transaction of that
    // type could not be saved.
    val canRemove: Boolean = true,
    @param:StringRes val nameError: Int? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val isEditing: Boolean get() = editingId != null

    // An archived category is already out of the way; the trash can only still delete it,
    // and only while nothing uses it.
    val showDelete: Boolean
        get() = isEditing && canRemove && !(isArchived && transactionCount > 0)
}
