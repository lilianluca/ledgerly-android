package com.lilianluca.ledgerly.ui.navigation

import kotlinx.serialization.Serializable

// A new category of the type on the open tab (a Boolean: plain types are the simplest
// route arguments).
@Serializable
data class AddCategory(val isIncome: Boolean)
