package com.example.inventory.create.domain.usecase

import com.example.inventory.create.domain.model.CreateProduct
import com.example.inventory.create.domain.repository.CreateRepository

class CreateProductUseCase(private val repository: CreateRepository) {
    suspend operator fun invoke(product: CreateProduct) = repository.createProduct(product)
}