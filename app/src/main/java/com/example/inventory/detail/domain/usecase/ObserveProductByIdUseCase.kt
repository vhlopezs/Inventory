package com.example.inventory.detail.domain.usecase

import com.example.inventory.detail.domain.repository.DetailRepository

class ObserveProductByIdUseCase(private val repository: DetailRepository) {
    operator fun invoke(productId: Int) = repository.observeProductById(productId)
}