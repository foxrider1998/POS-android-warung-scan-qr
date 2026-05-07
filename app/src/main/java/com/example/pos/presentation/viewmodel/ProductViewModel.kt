package com.example.pos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pos.domain.model.Product
import com.example.pos.domain.repository.PosRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: PosRepository
) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories = repository.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val suppliers = repository.getAllSuppliers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addProduct(name: String, price: Double, stock: Int, barcode: String, categoryId: Int = 1, supplierId: Int = 1, imageUrl: String? = null) {
        viewModelScope.launch {
            repository.insertProduct(
                Product(
                    name = name,
                    price = price,
                    stock = stock,
                    barcode = barcode,
                    categoryId = categoryId,
                    supplierId = supplierId,
                    imageUrl = imageUrl
                )
            )
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            repository.insertCategory(com.example.pos.domain.model.Category(name = name))
        }
    }

    fun updateCategory(category: com.example.pos.domain.model.Category) {
        viewModelScope.launch {
            repository.insertCategory(category)
        }
    }

    fun deleteCategory(category: com.example.pos.domain.model.Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun importCsv(csvContent: String, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val result = repository.importProductsFromCsv(csvContent)
            onResult(result)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun deleteAllProducts() {
        viewModelScope.launch {
            repository.deleteAllProducts()
        }
    }

    fun addDummyProduct() {
        viewModelScope.launch {
            repository.insertProduct(
                Product(
                    name = "Sample Product ${System.currentTimeMillis() % 1000}",
                    price = 15000.0,
                    stock = 50,
                    barcode = "123456789",
                    categoryId = 1,
                    supplierId = 1
                )
            )
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product)
        }
    }

    fun addWarkopProducts() {
        // Ensure Categories exist (Maintaining Angkringan & Warung context)
        viewModelScope.launch {
            repository.insertCategory(com.example.pos.domain.model.Category(id = 1, name = "Makanan"))
            repository.insertCategory(com.example.pos.domain.model.Category(id = 2, name = "Minuman"))
            repository.insertCategory(com.example.pos.domain.model.Category(id = 3, name = "Rokok"))
            repository.insertCategory(com.example.pos.domain.model.Category(id = 4, name = "Lain-lain"))
        }

        val warkopProducts = listOf(
            Product(name = "Indomie Goreng Original", price = 3000.0, stock = 40, barcode = "070662010011", categoryId = 1, supplierId = 1),
            Product(name = "Indomie Goreng Aceh", price = 3500.0, stock = 20, barcode = "070662010012", categoryId = 1, supplierId = 1),
            Product(name = "Indomie Soto Lamongan", price = 3000.0, stock = 30, barcode = "070662010013", categoryId = 1, supplierId = 1),
            Product(name = "Kopi Kapal Api Mix", price = 2500.0, stock = 100, barcode = "0880001001", categoryId = 2, supplierId = 1),
            Product(name = "Good Day Freeze", price = 3000.0, stock = 50, barcode = "0880001002", categoryId = 2, supplierId = 1),
            Product(name = "Teh Sisri Gula Batu", price = 1000.0, stock = 120, barcode = "0880001003", categoryId = 2, supplierId = 1),
            Product(name = "Nutrisari Jeruk Peras", price = 3000.0, stock = 60, barcode = "0880001004", categoryId = 2, supplierId = 1),
            Product(name = "Extra Joss", price = 2000.0, stock = 80, barcode = "0880001005", categoryId = 2, supplierId = 1),
            Product(name = "Kukubima Ener-G", price = 2000.0, stock = 80, barcode = "0880001006", categoryId = 2, supplierId = 1),
            Product(name = "Garam Filter (Eceran)", price = 2500.0, stock = 200, barcode = "0990001001", categoryId = 3, supplierId = 1),
            Product(name = "Dji Sam Soe (Eceran)", price = 2500.0, stock = 120, barcode = "0990001002", categoryId = 3, supplierId = 1)
        )
        
        viewModelScope.launch {
            warkopProducts.forEach { 
                repository.insertProduct(it)
            }
        }
    }

    fun addAlfamartProducts() {
        val alfaProducts = listOf(
            Product(name = "Aqua Botol 600ml", price = 3500.0, stock = 48, barcode = "8998899000015", categoryId = 2, supplierId = 1),
            Product(name = "Pocari Sweat 500ml", price = 7500.0, stock = 24, barcode = "8992753231015", categoryId = 2, supplierId = 1),
            Product(name = "Silver Queen Almond 62g", price = 15500.0, stock = 15, barcode = "8991002300305", categoryId = 1, supplierId = 1),
            Product(name = "Chitato Sapi Panggang 68g", price = 12500.0, stock = 20, barcode = "8992008101015", categoryId = 1, supplierId = 1),
            Product(name = "Pringles Original 107g", price = 22500.0, stock = 10, barcode = "8886008101015", categoryId = 1, supplierId = 1),
            Product(name = "Lifebuoy Red 75g", price = 4500.0, stock = 30, barcode = "8999999000015", categoryId = 4, supplierId = 1),
            Product(name = "Pepsodent White 190g", price = 14500.0, stock = 25, barcode = "8999999000022", categoryId = 4, supplierId = 1),
            Product(name = "Sedaap Mie Goreng 90g", price = 3100.0, stock = 80, barcode = "8998866200225", categoryId = 1, supplierId = 1),
            Product(name = "Ultra Milk Cokelat 250ml", price = 6500.0, stock = 36, barcode = "8991001100012", categoryId = 2, supplierId = 1),
            Product(name = "Garnier Men ACNO 100ml", price = 34500.0, stock = 12, barcode = "8991313100015", categoryId = 4, supplierId = 1)
        )

        viewModelScope.launch {
            alfaProducts.forEach {
                repository.insertProduct(it)
            }
        }
    }
}
