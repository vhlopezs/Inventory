package com.example.inventory.edit.domain.usecase

import com.example.inventory.edit.domain.repository.EditRepository

class GetProductByIdUseCase(private val repository: EditRepository) {
    suspend operator fun invoke(productId: Int) = repository.getProductById(productId)
}