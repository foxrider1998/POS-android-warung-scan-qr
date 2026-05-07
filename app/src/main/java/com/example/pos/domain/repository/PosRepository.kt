package com.example.pos.domain.repository

import com.example.pos.domain.model.Category
import com.example.pos.domain.model.Product
import com.example.pos.domain.model.Supplier
import com.example.pos.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface PosRepository {
    // Products
    fun getAllProducts(): Flow<List<Product>>
    suspend fun getProductByBarcode(barcode: String): Product?
    suspend fun insertProduct(product: Product)
    suspend fun insertProducts(products: List<Product>)
    suspend fun importProductsFromCsv(csvContent: String): Result<Int>
    suspend fun deleteProduct(product: Product)
    suspend fun deleteAllProducts()

    // Categories
    fun getAllCategories(): Flow<List<Category>>
    suspend fun insertCategory(category: Category)
    suspend fun deleteCategory(category: Category)

    // Suppliers
    fun getAllSuppliers(): Flow<List<Supplier>>
    suspend fun insertSupplier(supplier: Supplier)
    suspend fun deleteSupplier(supplier: Supplier)

    // Transactions
    fun getAllTransactions(): Flow<List<Transaction>>
    suspend fun saveTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    
    // Sync
    suspend fun syncUnsyncedTransactions(): Result<Unit>
    suspend fun syncProductsFromRemote(): Result<Unit>
}
