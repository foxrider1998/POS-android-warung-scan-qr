package com.example.pos.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.pos.data.local.dao.CategoryDao
import com.example.pos.data.local.dao.ProductDao
import com.example.pos.data.local.dao.SupplierDao
import com.example.pos.data.local.dao.TransactionDao
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pos.data.local.entity.CategoryEntity
import com.example.pos.data.local.entity.ProductEntity
import com.example.pos.data.local.entity.SupplierEntity
import com.example.pos.data.local.entity.TransactionEntity
import com.example.pos.data.local.entity.TransactionItemEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider

@Database(
    entities = [
        ProductEntity::class,
        CategoryEntity::class,
        SupplierEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PosDatabase : RoomDatabase() {
    abstract val productDao: ProductDao
    abstract val categoryDao: CategoryDao
    abstract val supplierDao: SupplierDao
    abstract val transactionDao: TransactionDao

    companion object {
        fun callback(
            databaseProvider: Provider<PosDatabase>
        ) = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val database = databaseProvider.get()
                    
                    // Insert Default Supplier
                    database.supplierDao.insertSupplier(
                        SupplierEntity(id = 1, name = "UMUM", phone = "-")
                    )

                    // Insert Default Categories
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
                        database.categoryDao.insertCategory(
                            CategoryEntity(id = index + 1, name = name)
                        )
                    }
                }
            }
        }
    }
}
