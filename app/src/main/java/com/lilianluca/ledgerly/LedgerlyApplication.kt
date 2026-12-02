package com.lilianluca.ledgerly

import android.app.Application
import com.lilianluca.ledgerly.data.ExpenseRepository
import com.lilianluca.ledgerly.data.InMemoryExpenseRepository

class LedgerlyApplication : Application() {
    val expenseRepository: ExpenseRepository by lazy { InMemoryExpenseRepository() }
}
