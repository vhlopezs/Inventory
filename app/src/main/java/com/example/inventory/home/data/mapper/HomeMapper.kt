package com.example.inventory.home.data.mapper

import com.example.inventory.core.firebase.dto.ProductDto
import com.example.inventory.home.domain.model.Product

fun ProductDto.toDomain() = Product(
    documentId = id,
    name = name!!,
    category = category ?: "Empty Data",
    amount = amount?.toCurrencyFormat() ?: "0.00",
    stock = stock ?: 0,
    minimumStock = minimumStock ?: 0,
    imageUrl = imageUrl ?: "Empty Data"
)

fun Double.toCurrencyFormat(): String {
    return "%.2f".format(this)
}