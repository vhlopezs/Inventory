package com.example.inventory.home.data.repository

import com.example.inventory.core.firebase.remote.FirebaseRemoteDataSource
import com.example.inventory.core.supabase.remote.SupabaseRemoteDataSource
import com.example.inventory.home.data.mapper.toDomain
import com.example.inventory.home.domain.model.Product
import com.example.inventory.home.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class HomeRepositoryImpl(private val firebase: FirebaseRemoteDataSource,
    private val supabase: SupabaseRemoteDataSource) : HomeRepository {
    override fun observeProducts(): Flow<Result<List<Product>>> {
        return supabase.observeProducts()
            .map { dtos -> Result.success(dtos.map { it.toDomain() }) }
            .catch { e -> emit(Result.failure(e)) }
    }

    override suspend fun getAllProducts(): Result<List<Product>> = runCatching{
        supabase.getProducts().map { it.toDomain() }
    }
}