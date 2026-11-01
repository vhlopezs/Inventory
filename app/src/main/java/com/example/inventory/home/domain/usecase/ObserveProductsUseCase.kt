package com.example.inventory.home.domain.usecase

import com.example.inventory.home.domain.model.Product
import com.example.inventory.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow

class ObserveProductsUseCase(private val repository: HomeRepository) {
    operator fun invoke(): Flow<Result<List<Product>>> = repository.observeProducts()
}