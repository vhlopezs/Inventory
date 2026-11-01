package com.example.inventory.edit.data.mapper

import com.example.inventory.core.firebase.dto.ProductDto
import com.example.inventory.edit.domain.model.EditProduct
import com.example.inventory.edit.domain.model.Product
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
)

fun EditProduct.toDto() = ProductDto(
    id = id,
    name = name,
    description = description,
    category = category,
    amount = amount.toDouble(),
    stock = stock,
    minimumStock = minimumStock,
    imageUrl = remoteImage,
)