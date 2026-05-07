package com.example.pos.data.mapper

import com.example.pos.data.local.entity.CategoryEntity
import com.example.pos.data.local.entity.ProductEntity
import com.example.pos.data.local.entity.SupplierEntity
import com.example.pos.data.local.entity.TransactionEntity
import com.example.pos.data.local.entity.TransactionItemEntity
import com.example.pos.data.local.dao.TransactionWithItems
import com.example.pos.data.remote.ProductDto
import com.example.pos.domain.model.Category
import com.example.pos.domain.model.Product
import com.example.pos.domain.model.Supplier
import com.example.pos.domain.model.Transaction
import com.example.pos.domain.model.TransactionItem

// Product
fun ProductEntity.toDomain() = Product(
    id = id,
    name = name,
    price = price,
    stock = stock,
    barcode = barcode,
    categoryId = categoryId,
    supplierId = supplierId,
    imageUrl = imageUrl
)

fun Product.toEntity() = ProductEntity(
    id = id,
    name = name,
    price = price,
    stock = stock,
    barcode = barcode,
    categoryId = categoryId,
    supplierId = supplierId,
    imageUrl = imageUrl
)

fun ProductDto.toEntity() = ProductEntity(
    id = id,
    name = name,
    price = price,
    stock = stock,
    barcode = barcode,
    categoryId = categoryId,
    supplierId = supplierId,
    imageUrl = imageUrl
)

// Category
fun CategoryEntity.toDomain() = Category(id, name)
fun Category.toEntity() = CategoryEntity(id, name)

// Supplier
fun SupplierEntity.toDomain() = Supplier(id, name, phone)
fun Supplier.toEntity() = SupplierEntity(id, name, phone)

// Transaction
fun TransactionWithItems.toDomain() = Transaction(
    id = transaction.id,
    timestamp = transaction.timestamp,
    totalAmount = transaction.totalAmount,
    amountPaid = transaction.amountPaid,
    change = transaction.change,
    items = items.map { it.toDomain() },
    note = transaction.note,
    isDebt = transaction.isDebt,
    isSettled = transaction.isSettled,
    settledTimestamp = transaction.settledTimestamp,
    customerName = transaction.customerName,
    isSynced = transaction.isSynced
)

fun TransactionItemEntity.toDomain() = TransactionItem(
    productId = productId,
    productName = productName,
    price = price,
    quantity = quantity
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    timestamp = timestamp,
    totalAmount = totalAmount,
    amountPaid = amountPaid,
    change = change,
    note = note,
    isDebt = isDebt,
    isSettled = isSettled,
    settledTimestamp = settledTimestamp,
    customerName = customerName,
    isSynced = isSynced
)

fun TransactionItem.toEntity(transactionId: Long = 0) = TransactionItemEntity(
    transactionId = transactionId,
    productId = productId,
    productName = productName,
    price = price,
    quantity = quantity
)
