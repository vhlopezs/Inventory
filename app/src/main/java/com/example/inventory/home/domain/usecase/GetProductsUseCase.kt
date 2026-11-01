package com.example.inventory.home.domain.usecase

import com.example.inventory.home.domain.repository.HomeRepository

class GetProductsUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke() = repository.getAllProducts()
}