package com.example.pos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pos.domain.model.Product
import com.example.pos.domain.model.Transaction
import com.example.pos.domain.model.TransactionItem
import com.example.pos.domain.repository.PosRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.pos.domain.model.Category

data class PosState(
    val cartItems: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val amountPaid: Double = 0.0,
    val change: Double = 0.0,
    val note: String = "",
    val lowStockProducts: List<Product> = emptyList(),
    val allProducts: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",
    val debouncedSearchQuery: String = ""
)

data class CartItem(
    val product: Product,
    var quantity: Int = 1
)

@HiltViewModel
class PosViewModel @Inject constructor(
    private val repository: PosRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PosState())
    val state: StateFlow<PosState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllProducts().collect { products ->
                val lowStock = products.filter { it.stock <= 5 }
                _state.update { it.copy(
                    lowStockProducts = lowStock,
                    allProducts = products
                ) }
            }
        }
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _state.update { it.copy(categories = categories) }
            }
        }
    }

    fun updateNote(note: String) {
        _state.update { it.copy(note = note) }
    }

    private var searchJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // Debounce delay
            _state.update { it.copy(debouncedSearchQuery = query) }
        }
    }

    fun selectCategory(categoryId: Int?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun addProductToCart(barcode: String) {
        viewModelScope.launch {
            val product = repository.getProductByBarcode(barcode)
            if (product != null) {
                addProductToCart(product)
            }
        }
    }

    fun addProductToCart(product: Product) {
        _state.update { currentState ->
            val existingItemIndex = currentState.cartItems.indexOfFirst { it.product.id == product.id }
            val newCartItems = currentState.cartItems.toMutableList()

            if (existingItemIndex != -1) {
                val existingItem = newCartItems[existingItemIndex]
                newCartItems[existingItemIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
            } else {
                newCartItems.add(CartItem(product = product, quantity = 1))
            }

            val newTotal = newCartItems.sumOf { it.product.price * it.quantity }
            currentState.copy(
                cartItems = newCartItems,
                totalAmount = newTotal,
                change = calculateChange(currentState.amountPaid, newTotal)
            )
        }
    }

    fun removeProductFromCart(product: Product) {
        _state.update { currentState ->
            val newCartItems = currentState.cartItems.toMutableList()
            val existingItemIndex = newCartItems.indexOfFirst { it.product.id == product.id }
            
            if (existingItemIndex != -1) {
                val existingItem = newCartItems[existingItemIndex]
                if (existingItem.quantity > 1) {
                    newCartItems[existingItemIndex] = existingItem.copy(quantity = existingItem.quantity - 1)
                } else {
                    newCartItems.removeAt(existingItemIndex)
                }
            }

            val newTotal = newCartItems.sumOf { it.product.price * it.quantity }
            currentState.copy(
                cartItems = newCartItems,
                totalAmount = newTotal,
                change = calculateChange(currentState.amountPaid, newTotal)
            )
        }
    }

    fun clearItemCompletely(product: Product) {
        _state.update { currentState ->
            val newCartItems = currentState.cartItems.filter { it.product.id != product.id }
            val newTotal = newCartItems.sumOf { it.product.price * it.quantity }
            currentState.copy(
                cartItems = newCartItems,
                totalAmount = newTotal,
                change = calculateChange(currentState.amountPaid, newTotal)
            )
        }
    }

    fun updateAmountPaid(amount: Double) {
        _state.update { currentState ->
            currentState.copy(
                amountPaid = amount,
                change = calculateChange(amount, currentState.totalAmount)
            )
        }
    }

    fun setExactAmount() {
        _state.update { currentState ->
            currentState.copy(
                amountPaid = currentState.totalAmount,
                change = 0.0
            )
        }
    }

    private fun calculateChange(paid: Double, total: Double): Double {
        return if (paid > total) paid - total else 0.0
    }

    fun checkout(isDebt: Boolean = false, customerName: String? = null) {
        val currentState = _state.value
        if (currentState.cartItems.isEmpty()) return
        if (!isDebt && currentState.amountPaid < currentState.totalAmount) return

        viewModelScope.launch {
            val transaction = Transaction(
                totalAmount = currentState.totalAmount,
                amountPaid = if (isDebt) 0.0 else currentState.amountPaid,
                change = if (isDebt) 0.0 else currentState.change,
                note = currentState.note,
                isDebt = isDebt,
                customerName = customerName,
                items = currentState.cartItems.map { cartItem ->
                    TransactionItem(
                        productId = cartItem.product.id,
                        productName = cartItem.product.name,
                        price = cartItem.product.price,
                        quantity = cartItem.quantity
                    )
                }
            )
            repository.saveTransaction(transaction)
            // Clear cart after success
            _state.value = PosState()
        }
    }
}
