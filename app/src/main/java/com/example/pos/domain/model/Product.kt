package com.example.pos.domain.model

data class Product(
    val id: Int = 0,
    val name: String,
    val price: Double,
    val stock: Int,
    val barcode: String,
    val categoryId: Int,
    val supplierId: Int,
    val imageUrl: String? = null
)
