package com.example.inventory.edit.domain.repository

import com.example.inventory.edit.domain.model.EditProduct
import com.example.inventory.edit.domain.model.Product

interface EditRepository {
    suspend fun getProductById(productId: Int): Result<Product>

    suspend fun updateProduct(product: EditProduct): Result<Unit>
}