package com.example.inventory.detail.data.mapper

import com.example.inventory.core.firebase.dto.ProductDto
import com.example.inventory.detail.domain.model.Product
import com.example.inventory.home.data.mapper.toCurrencyFormat

fun ProductDto.toDomain() = Product(
    documentId = id,
    name = name!!,
    description = description!!,
    category = category!!,
    amount = amount?.toCurrencyFormat() ?: "0.00",
    stock = stock ?: 0,
    minimumStock = minimumStock ?: 0,
    imageUrl = imageUrl!!,
    isAvailable = ((stock ?: 0) >= (minimumStock ?: 0))
)