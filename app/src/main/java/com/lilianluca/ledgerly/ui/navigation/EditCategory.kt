package com.lilianluca.ledgerly.ui.navigation

import kotlinx.serialization.Serializable

// The same form as AddCategory, filled with the category with this id.
@Serializable
data class EditCategory(val id: Long)
