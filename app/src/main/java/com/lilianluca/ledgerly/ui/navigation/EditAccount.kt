package com.lilianluca.ledgerly.ui.navigation

import kotlinx.serialization.Serializable

// The same form as AddAccount, filled with the account with this id.
@Serializable
data class EditAccount(val id: Long)
