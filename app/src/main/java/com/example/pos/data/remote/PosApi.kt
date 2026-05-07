package com.example.pos.data.remote

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body

data class ProductDto(
    val id: Int,
    val name: String,
    val price: Double,
    val stock: Int,
    val barcode: String,
    val categoryId: Int,
    val supplierId: Int,
    val imageUrl: String? = null
)

data class TransactionSyncRequest(
    val id: Long,
    val timestamp: Long,
    val totalAmount: Double,
    val amountPaid: Double,
    val change: Double,
    val items: List<TransactionItemSyncRequest>
)

data class TransactionItemSyncRequest(
    val productId: Int,
    val quantity: Int,
    val price: Double
)

data class SyncResponse(
    val success: Boolean,
    val message: String
)

interface PosApi {
    @GET("products")
    suspend fun getProducts(): List<ProductDto>

    @POST("transactions/sync")
    suspend fun syncTransactions(@Body transactions: List<TransactionSyncRequest>): SyncResponse
}
