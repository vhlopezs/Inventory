package com.example.inventory.create.data.mapper

import com.example.inventory.core.firebase.dto.ProductDto
import com.example.inventory.core.supabase.dto.CreateProductDto
import com.example.inventory.create.domain.model.CreateProduct

fun CreateProduct.toDto() = CreateProductDto(
    name = name,
    category = category,
    description = description,
    amount = amount.toDouble(),
    stock = stock,
    minimumStock = minimumStock
)