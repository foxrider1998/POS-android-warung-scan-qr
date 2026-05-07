package com.example.pos.data.repository

import com.example.pos.data.local.dao.CategoryDao
import com.example.pos.data.local.dao.ProductDao
import com.example.pos.data.local.dao.SupplierDao
import com.example.pos.data.local.dao.TransactionDao
import com.example.pos.data.mapper.toDomain
import com.example.pos.data.mapper.toEntity
import com.example.pos.data.remote.PosApi
import com.example.pos.data.remote.TransactionItemSyncRequest
import com.example.pos.data.remote.TransactionSyncRequest
import com.example.pos.domain.model.Category
import com.example.pos.domain.model.Product
import com.example.pos.domain.model.Supplier
import com.example.pos.domain.model.Transaction
import com.example.pos.domain.repository.PosRepository
import com.opencsv.CSVParserBuilder
import com.opencsv.CSVReaderBuilder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.StringReader

class PosRepositoryImpl(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val supplierDao: SupplierDao,
    private val transactionDao: TransactionDao,
    private val posApi: PosApi
) : PosRepository {

    private val categoryCache = mutableMapOf<String, Int>()

    override fun getAllProducts(): Flow<List<Product>> {
        return productDao.getAllProducts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getProductByBarcode(barcode: String): Product? {
        return productDao.getProductByBarcode(barcode)?.toDomain()
    }

    override suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product.toEntity())
    }

    override suspend fun insertProducts(products: List<Product>) {
        // Room can handle large lists, but let's batch them just in case for SQLite limits
        products.chunked(1000).forEach { chunk ->
            productDao.insertProducts(chunk.map { it.toEntity() })
        }
    }

    override suspend fun importProductsFromCsv(csvContent: String): Result<Int> {
        return try {
            if (csvContent.isBlank()) return Result.success(0)

            // Auto‑detect delimiter: count commas vs semicolons in the first 1000 chars
            val sample = csvContent.take(1000)
            val commaCount = sample.count { it == ',' }
            val semicolonCount = sample.count { it == ';' }
            val delimiter = if (semicolonCount > commaCount) ';' else ','

            // Ensure categories are seeded before starting import
            seedCategoriesIfEmpty()

            val parser = CSVParserBuilder().withSeparator(delimiter).build()
            val reader = CSVReaderBuilder(StringReader(csvContent))
                .withCSVParser(parser)
                .build()

            val products = mutableListOf<Product>()
            val timestamp = System.currentTimeMillis()
            var importedCount = 0

            val iterator = reader.iterator()
            var isFirstRow = true

            while (iterator.hasNext()) {
                val row = iterator.next()

                // Skip header row
                if (isFirstRow) {
                    isFirstRow = false
                    val firstCol = row.getOrNull(0)?.lowercase() ?: ""
                    if (firstCol.contains("kode_barang") || firstCol.contains("nama") || firstCol.contains("no")) {
                        continue
                    }
                }

                // Minimal must have Name at index 4
                if (row.size < 5 || row[4].isBlank()) continue

                // Mapping based on barang.csv:
                // 4: NAMA
                // 17: HARGA_TOKO_1 (Price)
                // 14: TOKO (Stock)
                // 1: KODE_BARCODE (Barcode)
                // 0: KODE_BARANG (Fallback Barcode)

                val name = row[4]

                // Handle price: replace comma with dot and remove potential thousand separators if any
                val priceRaw = row.getOrNull(17)?.replace(".", "")?.replace(",", ".") ?: "0"
                val price = priceRaw.toDoubleOrNull() ?: 0.0

                val stock = row.getOrNull(14)?.toIntOrNull() ?: 0

                val barcode = row.getOrNull(1).let {
                    if (it.isNullOrBlank()) {
                        val kodeBarang = row.getOrNull(0)
                        if (kodeBarang.isNullOrBlank()) "BC-$timestamp-$importedCount" else kodeBarang
                    } else it
                }

                // Dynamic Category Mapping
                // Note: In a production app, you would typically check the database for these names
                // and insert them if they don't exist to get a real ID.

                // Dynamic Category Mapping
                val rawCategoryName = row.getOrNull(5)?.trim() ?: "LAIN-LAIN"
                val categoryId = getOrCreateCategoryId(rawCategoryName)

                products.add(
                    Product(
                        name = name,
                        price = price,
                        stock = stock,
                        barcode = barcode,
                        categoryId = categoryId,
                        supplierId = 1
                    )
                )
                importedCount++

                // Insert in batches of 1000 to keep memory low
                if (products.size >= 1000) {
                    insertProducts(products)
                    products.clear()
                }
            }

            // Final batch
            if (products.isNotEmpty()) {
                insertProducts(products)
            }

            Result.success(importedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product.toEntity())
    }

    override suspend fun deleteAllProducts() {
        productDao.deleteAllProducts()
    }

    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category.toEntity())
    }

    override fun getAllSuppliers(): Flow<List<Supplier>> {
        return supplierDao.getAllSuppliers().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertSupplier(supplier: Supplier) {
        supplierDao.insertSupplier(supplier.toEntity())
    }

    override suspend fun deleteSupplier(supplier: Supplier) {
        supplierDao.deleteSupplier(supplier.toEntity())
    }

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveTransaction(transaction: Transaction) {
        transactionDao.insertTransactionWithItems(
            transaction = transaction.toEntity(),
            items = transaction.items.map { it.toEntity() }
        )

        transaction.items.forEach { item ->
            productDao.updateStock(item.productId, item.quantity)
        }
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction.toEntity())
    }

    override suspend fun syncUnsyncedTransactions(): Result<Unit> {
        return try {
            val unsyncedTransactions = transactionDao.getUnsyncedTransactions()
            if (unsyncedTransactions.isNotEmpty()) {
                val syncRequests = unsyncedTransactions.map { t ->
                    TransactionSyncRequest(
                        id = t.transaction.id,
                        timestamp = t.transaction.timestamp,
                        totalAmount = t.transaction.totalAmount,
                        amountPaid = t.transaction.amountPaid,
                        change = t.transaction.change,
                        items = t.items.map { item ->
                            TransactionItemSyncRequest(
                                productId = item.productId,
                                quantity = item.quantity,
                                price = item.price
                            )
                        }
                    )
                }

                val response = posApi.syncTransactions(syncRequests)
                if (response.success) {
                    transactionDao.markTransactionsAsSynced(unsyncedTransactions.map { it.transaction.id })
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncProductsFromRemote(): Result<Unit> {
        return try {
            val remoteProducts = posApi.getProducts()
            remoteProducts.forEach { dto ->
                productDao.insertProduct(dto.toEntity())
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun getOrCreateCategoryId(name: String): Int {
        val uppercaseName = name.uppercase()
        
        // 1. Check Cache
        categoryCache[uppercaseName]?.let { return it }

        // 2. Fuzzy Mapping (Hardcoded Standard IDs)
        val standardId = when {
            uppercaseName.contains("ALAT BANGUNAN") -> 2
            uppercaseName.contains("ALAT LISTRIK") -> 3
            uppercaseName.contains("ALAT RUMAH TANGGA") -> 4
            uppercaseName.contains("BEER") -> 5
            uppercaseName.contains("BERAS") -> 6
            uppercaseName.contains("BISKUIT") -> 7
            uppercaseName.contains("BUMBU") -> 8
            uppercaseName.contains("COKELAT") -> 9
            uppercaseName.contains("DETERGEN") -> 10
            uppercaseName.contains("DIET FOOD") -> 11
            uppercaseName.contains("ELEKTRONIK") -> 12
            uppercaseName.contains("ES") -> 13
            uppercaseName.contains("GULAPUTIH") -> 14
            uppercaseName.contains("JAS HUJAN") -> 15
            uppercaseName.contains("KACANG TANAH") -> 16
            uppercaseName.contains("KAPAS") -> 17
            uppercaseName.contains("KECAP") || uppercaseName.contains("SAUCE") -> 18
            uppercaseName.contains("KONSINYASI") -> 19
            uppercaseName.contains("KOSMETIK") -> 20
            uppercaseName.contains("MAKANAN BAYI") -> 21
            uppercaseName.contains("MAKANAN HEWAN") -> 22
            uppercaseName.contains("MAKANAN KALENG") -> 23
            uppercaseName.contains("MAKANAN PAGI") -> 24
            uppercaseName.contains("MAKANAN") -> 25
            uppercaseName.contains("MANISAN") -> 26
            uppercaseName.contains("MENTEGA") -> 27
            uppercaseName.contains("MIE") -> 28
            uppercaseName.contains("MINUMAN") -> 29
            uppercaseName.contains("MINYAK GORENG") -> 30
            uppercaseName.contains("MINYAK RAMBUT") -> 31
            uppercaseName.contains("OBATAN") -> 32
            uppercaseName.contains("PAKAIAN") -> 33
            uppercaseName.contains("PAMPERS") -> 34
            uppercaseName.contains("PARFUM") -> 35
            uppercaseName.contains("PASTA") -> 36
            uppercaseName.contains("PECAH BELAH") -> 37
            uppercaseName.contains("PEMBALUT WANITA") -> 38
            uppercaseName.contains("PEMBERSIH") -> 39
            uppercaseName.contains("PERMEN") -> 40
            uppercaseName.contains("PRODUCT BAYI") -> 41
            uppercaseName.contains("ROKOK") -> 42
            uppercaseName.contains("SABUN") || uppercaseName.contains("SAMPHOO") -> 43
            uppercaseName.contains("SEMIR SEPATU") -> 44
            uppercaseName.contains("SLAI") || uppercaseName.contains("JAM") -> 45
            uppercaseName.contains("SNACK") -> 46
            uppercaseName.contains("STATIONERY") -> 47
            uppercaseName.contains("SUSU") -> 48
            uppercaseName.contains("SYRUP") -> 49
            uppercaseName.contains("TANDAS") -> 50
            uppercaseName.contains("TEH") || uppercaseName.contains("KOPI") -> 51
            uppercaseName.contains("TEPUNG") -> 52
            uppercaseName.contains("TISSUE") -> 53
            else -> null
        }

        if (standardId != null) {
            // Ensure the standard category actually exists in the database
            val existing = categoryDao.getCategoryById(standardId)
            if (existing == null) {
                val standardName = getStandardNameForId(standardId)
                categoryDao.insertCategory(
                    com.example.pos.data.local.entity.CategoryEntity(id = standardId, name = standardName)
                )
            }
            categoryCache[uppercaseName] = standardId
            return standardId
        }

        // 3. Exact Database Search
        val existing = categoryDao.getCategoryByName(name)
        if (existing != null) {
            categoryCache[uppercaseName] = existing.id
            return existing.id
        }

        // 4. Dynamic Creation
        val newId = categoryDao.insertCategory(
            com.example.pos.data.local.entity.CategoryEntity(name = name)
        ).toInt()
        
        categoryCache[uppercaseName] = newId
        return newId
    }

    private suspend fun seedCategoriesIfEmpty() {
        if (categoryDao.getCategoryCount() == 0) {
            val defaultCategories = listOf(
                "LAIN-LAIN / UMUM", "ALAT BANGUNAN", "ALAT LISTRIK", "ALAT RUMAH TANGGA",
                "BEER", "BERAS", "BISKUIT", "BUMBU", "COKELAT", "DETERGEN", "DIET FOOD",
                "ELEKTRONIK", "ES", "GULAPUTIH", "JAS HUJAN", "KACANG TANAH", "KAPAS",
                "KECAP / SAUCE", "KONSINYASI", "KOSMETIK", "MAKANAN BAYI", "MAKANAN HEWAN",
                "MAKANAN KALENG", "MAKANAN PAGI", "MAKANAN", "MANISAN", "MENTEGA", "MIE",
                "MINUMAN", "MINYAK GORENG", "MINYAK RAMBUT", "OBATAN", "PAKAIAN", "PAMPERS",
                "PARFUM", "PASTA", "PECAH BELAH", "PEMBALUT WANITA", "PEMBERSIH", "PERMEN",
                "PRODUCT BAYI", "ROKOK", "SABUN / SAMPHOO", "SEMIR SEPATU", "SLAI / JAM",
                "SNACK", "STATIONERY", "SUSU", "SYRUP", "TANDAS", "TEH / KOPI", "TEPUNG", "TISSUE"
            )

            defaultCategories.forEachIndexed { index, name ->
                categoryDao.insertCategory(
                    com.example.pos.data.local.entity.CategoryEntity(id = index + 1, name = name)
                )
            }
        }
        
        // Also ensure default supplier exists
        if (supplierDao.getSupplierCount() == 0) {
            supplierDao.insertSupplier(
                com.example.pos.data.local.entity.SupplierEntity(id = 1, name = "UMUM", phone = "-")
            )
        }
    }

    private fun getStandardNameForId(id: Int): String {
        val names = listOf(
            "LAIN-LAIN / UMUM", "ALAT BANGUNAN", "ALAT LISTRIK", "ALAT RUMAH TANGGA",
            "BEER", "BERAS", "BISKUIT", "BUMBU", "COKELAT", "DETERGEN", "DIET FOOD",
            "ELEKTRONIK", "ES", "GULAPUTIH", "JAS HUJAN", "KACANG TANAH", "KAPAS",
            "KECAP / SAUCE", "KONSINYASI", "KOSMETIK", "MAKANAN BAYI", "MAKANAN HEWAN",
            "MAKANAN KALENG", "MAKANAN PAGI", "MAKANAN", "MANISAN", "MENTEGA", "MIE",
            "MINUMAN", "MINYAK GORENG", "MINYAK RAMBUT", "OBATAN", "PAKAIAN", "PAMPERS",
            "PARFUM", "PASTA", "PECAH BELAH", "PEMBALUT WANITA", "PEMBERSIH", "PERMEN",
            "PRODUCT BAYI", "ROKOK", "SABUN / SAMPHOO", "SEMIR SEPATU", "SLAI / JAM",
            "SNACK", "STATIONERY", "SUSU", "SYRUP", "TANDAS", "TEH / KOPI", "TEPUNG", "TISSUE"
        )
        return names.getOrNull(id - 1) ?: "LAIN-LAIN / UMUM"
    }
}
