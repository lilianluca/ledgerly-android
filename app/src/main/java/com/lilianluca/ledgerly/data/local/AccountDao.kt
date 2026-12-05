package com.lilianluca.ledgerly.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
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
}
