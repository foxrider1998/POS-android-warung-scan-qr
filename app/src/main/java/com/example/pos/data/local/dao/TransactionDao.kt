package com.example.pos.data.local.dao

import androidx.room.*
import com.example.pos.data.local.entity.TransactionEntity
import com.example.pos.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.flow.Flow

data class TransactionWithItems(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId"
    )
    val items: List<TransactionItemEntity>
)

@Dao
interface TransactionDao {
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionWithItems>>

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert
    suspend fun insertTransactionItems(items: List<TransactionItemEntity>)

    @Transaction
    suspend fun insertTransactionWithItems(
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>
    ) {
        val transactionId = insertTransaction(transaction)
        val itemsWithTransactionId = items.map { it.copy(transactionId = transactionId) }
        insertTransactionItems(itemsWithTransactionId)
    }

    @Query("SELECT * FROM transactions WHERE isSynced = 0")
    suspend fun getUnsyncedTransactions(): List<TransactionWithItems>

    @Query("UPDATE transactions SET isSynced = 1 WHERE id IN (:transactionIds)")
    suspend fun markTransactionsAsSynced(transactionIds: List<Long>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)
}
