package com.example.inventory.create.domain.repository

import com.example.inventory.create.domain.model.CreateProduct

interface CreateRepository {
    suspend fun createProduct(product: CreateProduct): Result<Unit>
}