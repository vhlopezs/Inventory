package com.example.inventory.detail.domain.repository

import com.example.inventory.detail.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface DetailRepository {
    fun observeProductById(productId: Int): Flow<Result<Product>>

    suspend fun deleteProduct(productId: Int, imageUrl: String): Result<Unit>
}