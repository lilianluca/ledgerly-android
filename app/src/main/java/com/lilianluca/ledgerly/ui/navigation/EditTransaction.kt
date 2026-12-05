package com.lilianluca.ledgerly.ui.navigation

import kotlinx.serialization.Serializable

// The same form as AddTransaction, filled with the transaction with this id.
@Serializable
data class EditTransaction(val id: Long)
