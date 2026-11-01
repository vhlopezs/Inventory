package com.example.inventory.detail.domain.usecase

import com.example.inventory.detail.domain.repository.DetailRepository

class DeleteProductUseCase(private val repository: DetailRepository) {
    suspend operator fun invoke(productId: Int, imageUrl: String) =
        repository.deleteProduct(productId, imageUrl)
}