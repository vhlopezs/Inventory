package com.example.inventory.detail.data.repository

import com.example.inventory.core.firebase.remote.FirebaseRemoteDataSource
import com.example.inventory.core.supabase.remote.SupabaseRemoteDataSource
import com.example.inventory.detail.data.mapper.toDomain
import com.example.inventory.detail.domain.model.Product
import com.example.inventory.detail.domain.repository.DetailRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DetailRepositoryImpl(
    private val firebase: FirebaseRemoteDataSource,
    private val supabase: SupabaseRemoteDataSource
) : DetailRepository {
    override fun observeProductById(productId: Int): Flow<Result<Product>> {
        return supabase.observeProduct(id = productId)
            .map { dto -> Result.success(dto.toDomain()) }
            .catch { e -> emit(Result.failure(e)) }
    }

    override suspend fun deleteProduct(
        productId: Int,
        imageUrl: String
    ): Result<Unit> = runCatching {
        supabase.deleteById(documentId = productId)
        supabase.deleteImage(url = imageUrl)
    }

}