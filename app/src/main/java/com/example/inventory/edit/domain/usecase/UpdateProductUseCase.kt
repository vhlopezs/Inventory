package com.example.inventory.edit.domain.usecase

import com.example.inventory.edit.domain.model.EditProduct
import com.example.inventory.edit.domain.repository.EditRepository

class UpdateProductUseCase(private val repository: EditRepository) {
    suspend operator fun invoke(product: EditProduct) = repository.updateProduct(product)
}