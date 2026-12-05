package com.lilianluca.ledgerly.testing

import com.lilianluca.ledgerly.data.AccountRemoval
import com.lilianluca.ledgerly.data.AccountRepository
import com.lilianluca.ledgerly.data.CategoryRemoval
import com.lilianluca.ledgerly.data.CategoryRepository
import com.lilianluca.ledgerly.data.TransactionRepository
import com.lilianluca.ledgerly.data.UserPreferencesRepository
import com.lilianluca.ledgerly.model.Account
import com.lilianluca.ledgerly.model.AccountType
import com.lilianluca.ledgerly.model.Category
import com.lilianluca.ledgerly.model.CategoryColor
import com.lilianluca.ledgerly.model.CategoryIcon
import com.lilianluca.ledgerly.model.CategoryType
import com.lilianluca.ledgerly.model.Transaction
import com.lilianluca.ledgerly.model.TransactionType
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// In-memory stand-ins for the Room and DataStore repositories. The ViewModels only know the
// interfaces, so tests can give them these and check what was saved, without a database.

class FakeTransactionRepository(initial: List<Transaction> = emptyList()) : TransactionRepository {
    val transactions = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<Transaction>> = transactions

    override suspend fun add(
        type: TransactionType,
        amount: Long,
        description: String,
        category: Category?,
        accountId: Long,
        toAccountId: Long?,
        date: LocalDate
    ) {
        val id = (transactions.value.maxOfOrNull { it.id } ?: 0) + 1
        transactions.update {
            it + Transaction(id, amount, description, category, date, type, accountId, toAccountId)
        }
    }

    override suspend fun getById(id: Long): Transaction? = transactions.value.find { it.id == id }

    override suspend fun update(transaction: Transaction) {
        transactions.update { list ->
            list.map {
                if (it.id ==
                    transaction.id
                ) {
                    transaction
                } else {
                    it
                }
            }
        }
    }

    override suspend fun delete(id: Long): Boolean {
        val found = getById(id) != null
        transactions.update { list -> list.filterNot { it.id == id } }
        return found
    }

    override suspend fun restore(transaction: Transaction) {
        transactions.update { it + transaction }
    }
}

class FakeAccountRepository(initial: List<Account> = emptyList()) : AccountRepository {
    val accounts = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<Account>> = accounts

    override suspend fun add(name: String, type: AccountType, initialBalance: Long) {
        val id = (accounts.value.maxOfOrNull { it.id } ?: 0) + 1
        accounts.update { it + Account(id, name, type, initialBalance, initialBalance) }
    }

    override suspend fun getById(id: Long): Account? = accounts.value.find { it.id == id }

    override suspend fun update(id: Long, name: String, type: AccountType, initialBalance: Long) {
        accounts.update { list ->
            list.map {
                if (it.id ==
                    id
                ) {
                    it.copy(name = name, type = type, initialBalance = initialBalance)
                } else {
                    it
                }
            }
        }
    }

    override fun observeNames(): Flow<Map<Long, String>> =
        accounts.map { list -> list.associate { it.id to it.name } }

    override suspend fun remove(id: Long): AccountRemoval {
        accounts.update { list -> list.filterNot { it.id == id } }
        return AccountRemoval.DELETED
    }

    override suspend fun restore(account: Account, removal: AccountRemoval) {
        accounts.update { it + account }
    }
}

// Gives the categories in the order it got them; tests pass them already "sorted by usage".
class FakeCategoryRepository(initial: List<Category> = emptyList()) : CategoryRepository {
    val categories = MutableStateFlow(initial)

    override fun observeActive(): Flow<List<Category>> =
        categories.map { list -> list.filterNot { it.isArchived } }

    override fun observeAll(): Flow<List<Category>> = categories

    // How many transactions use each category (by id); tests set it directly.
    val usage = mutableMapOf<Long, Int>()

    override suspend fun getById(id: Long): Category? = categories.value.find { it.id == id }

    override suspend fun add(
        type: CategoryType,
        name: String,
        icon: CategoryIcon,
        color: CategoryColor,
        isEssential: Boolean
    ) {
        val id = (categories.value.maxOfOrNull { it.id } ?: 0) + 1
        categories.update { it + Category(id, type, name, null, icon, color, isEssential) }
    }

    override suspend fun update(category: Category) {
        categories.update { list -> list.map { if (it.id == category.id) category else it } }
    }

    override suspend fun countTransactions(id: Long): Int = usage[id] ?: 0

    override suspend fun remove(id: Long): CategoryRemoval = if (countTransactions(id) > 0) {
        categories.update { list ->
            list.map { if (it.id == id) it.copy(isArchived = true) else it }
        }
        CategoryRemoval.ARCHIVED
    } else {
        categories.update { list -> list.filterNot { it.id == id } }
        CategoryRemoval.DELETED
    }

    override suspend fun restore(category: Category, removal: CategoryRemoval) {
        categories.update { list -> list.filterNot { it.id == category.id } + category }
    }
}

class FakeUserPreferencesRepository(
    lastExpenseCategoryId: Long? = null,
    lastIncomeCategoryId: Long? = null,
    lastAccountId: Long? = null
) : UserPreferencesRepository {
    override val lastExpenseCategoryId = MutableStateFlow(lastExpenseCategoryId)
    override val lastIncomeCategoryId = MutableStateFlow(lastIncomeCategoryId)
    override val lastAccountId = MutableStateFlow(lastAccountId)
    override val changesInCrowns = MutableStateFlow(false)

    override suspend fun setLastCategoryId(type: CategoryType, id: Long) {
        when (type) {
            CategoryType.EXPENSE -> lastExpenseCategoryId.value = id
            CategoryType.INCOME -> lastIncomeCategoryId.value = id
        }
    }

    override suspend fun setLastAccountId(id: Long) {
        lastAccountId.value = id
    }

    override suspend fun setChangesInCrowns(value: Boolean) {
        changesInCrowns.value = value
    }
}
