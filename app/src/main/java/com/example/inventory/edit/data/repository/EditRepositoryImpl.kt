package com.example.inventory.edit.data.repository

import android.util.Log
import com.example.inventory.core.firebase.remote.FirebaseRemoteDataSource
import com.example.inventory.core.supabase.remote.SupabaseRemoteDataSource
import com.example.inventory.edit.data.mapper.toDomain
import com.example.inventory.edit.data.mapper.toDto
import com.example.inventory.edit.domain.model.EditProduct
import com.example.inventory.edit.domain.model.Product
import com.example.inventory.edit.domain.repository.EditRepository

class EditRepositoryImpl(
    private val firebase: FirebaseRemoteDataSource,
    private val supabase: SupabaseRemoteDataSource
) : EditRepository {
    override suspend fun getProductById(productId: Int): Result<Product> = runCatching {
        val product = supabase.getProductById(documentId = productId).toDomain()
        product
    }

    override suspend fun updateProduct(product: EditProduct): Result<Unit> = runCatching {
        val imageUrl = if (product.localImage != null) {
            val pathSupabase = product.remoteImage

            //Eliminar imagen de supabase
            supabase.deleteImage(pathSupabase)

            val newUrl = supabase.uploadImage(product.localImage)
            newUrl
        } else {
            product.remoteImage
        }

        Log.d("EditRImpl-LOG", "$product")
        supabase.updateProduct(product.copy(remoteImage = imageUrl).toDto())
    }
}