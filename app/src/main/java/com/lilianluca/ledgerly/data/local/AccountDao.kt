package com.lilianluca.ledgerly.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.lilianluca.ledgerly.model.AccountType
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query(
        """
        SELECT accounts.*,
        accounts.initial_balance + COALESCE(SUM(
            CASE
                WHEN transactions.type = 'EXPENSE' THEN -transactions.amount
                WHEN transactions.type = 'INCOME' THEN transactions.amount
                WHEN transactions.type = 'REFUND' THEN transactions.amount
                WHEN transactions.type = 'INVESTMENT' THEN -transactions.amount
                WHEN transactions.type = 'TRANSFER'
                    AND transactions.account_id = accounts.id THEN -transactions.amount
                WHEN transactions.type = 'TRANSFER'
                    AND transactions.to_account_id = accounts.id THEN transactions.amount
            END
        ), 0) AS balance
        FROM accounts
        LEFT JOIN transactions
            ON transactions.account_id = accounts.id
            OR transactions.to_account_id = accounts.id
        WHERE accounts.is_archived = 0
        GROUP BY accounts.id
        ORDER BY accounts.id
    """
    )
    fun observeWithBalance(): Flow<List<AccountWithBalance>>

    @Insert
    suspend fun insert(account: AccountEntity): Long

    // Only the columns the form edits; is_archived stays as it is.
    @Query(
        """
        UPDATE accounts
        SET name = :name, type = :type, initial_balance = :initialBalance
        WHERE id = :id
    """
    )
    suspend fun update(id: Long, name: String, type: AccountType, initialBalance: Long): Int

    @Query("SELECT id, name FROM accounts")
    fun observeNames(): Flow<List<AccountName>>

    @Query("SELECT COUNT(*) FROM transactions WHERE account_id = :id OR to_account_id = :id")
    suspend fun countTransactions(id: Long): Int

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("UPDATE accounts SET is_archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean): Int

    // An account with transactions cannot be deleted (the foreign keys forbid it, and the
    // transactions would lose their account), so it is archived instead. @Transaction runs
    // the count and the change together, so nothing can be added in between.
    // Returns true when the account was archived, false when it was deleted.
    @Transaction
    suspend fun deleteOrArchive(id: Long): Boolean {
        val hasTransactions = countTransactions(id) > 0
        if (hasTransactions) setArchived(id, archived = true) else deleteById(id)
        return hasTransactions
    }
}
