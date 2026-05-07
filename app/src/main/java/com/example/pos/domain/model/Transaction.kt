package com.example.pos.domain.model

data class Transaction(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val amountPaid: Double,
    val change: Double,
    val items: List<TransactionItem>,
    val note: String? = null,
    val isDebt: Boolean = false,
    val isSettled: Boolean = false,
    val settledTimestamp: Long? = null,
    val customerName: String? = null,
    val isSynced: Boolean = false
)

data class TransactionItem(
    val productId: Int,
    val productName: String,
    val price: Double,
    val quantity: Int
)
