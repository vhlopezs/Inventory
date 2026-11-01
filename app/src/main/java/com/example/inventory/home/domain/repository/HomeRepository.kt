package com.example.inventory.home.domain.repository

import com.example.inventory.home.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun observeProducts(): Flow<Result<List<Product>>>

    suspend fun getAllProducts(): Result<List<Product>>
}