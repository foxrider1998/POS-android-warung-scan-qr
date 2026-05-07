package com.example.pos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val amountPaid: Double,
    val change: Double,
    val note: String? = null,
    val isDebt: Boolean = false,
    val isSettled: Boolean = false,
    val settledTimestamp: Long? = null,
    val customerName: String? = null,
    val isSynced: Boolean = false
)

@Entity(tableName = "transaction_items")
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val productId: Int,
    val productName: String,
    val price: Double,
    val quantity: Int
)
