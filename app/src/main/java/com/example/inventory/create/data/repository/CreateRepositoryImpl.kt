package com.example.inventory.create.data.repository

import com.example.inventory.core.firebase.remote.FirebaseRemoteDataSource
import com.example.inventory.core.supabase.remote.SupabaseRemoteDataSource
import com.example.inventory.create.data.mapper.toDto
import com.example.inventory.create.domain.model.CreateProduct
import com.example.inventory.create.domain.repository.CreateRepository

class CreateRepositoryImpl(
    private val firebase: FirebaseRemoteDataSource,
    private val supabase: SupabaseRemoteDataSource
) : CreateRepository {
    override suspend fun createProduct(product: CreateProduct): Result<Unit> = runCatching {
        val productDto = product.toDto()

        val publicUrl = supabase.uploadImage(product.imageUri)

        //supabase
        supabase.createProduct(productDto.copy(imageUrl = publicUrl))

//        firebase.create(productDto.copy(urlImg = publicUrl))
    }
}