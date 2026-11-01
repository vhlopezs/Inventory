package com.example.inventory.core.supabase.remote

import android.net.Uri
import com.example.inventory.core.firebase.dto.ProductDto
import com.example.inventory.core.supabase.dto.CreateProductDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.selectAsFlow
import io.github.jan.supabase.realtime.selectSingleValueAsFlow
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.storage.upload
import kotlinx.coroutines.flow.Flow

@OptIn(SupabaseExperimental::class)
class SupabaseRemoteDataSource(supabaseClient: SupabaseClient) {

    private val productTable = supabaseClient.from("Products")

    private val bucket = supabaseClient.storage.from(bucketId = "products")

    //create product
    suspend fun createProduct(createProductDto: CreateProductDto) =
        productTable.insert(createProductDto)
    suspend fun uploadImage(uri: Uri): String {
        val path = "GT01/GT01_${System.currentTimeMillis()}.jpg"

        bucket.upload(path = path, uri = uri)

        return bucket.publicUrl(path)
    }

    suspend fun deleteImage(url: String) {
        val path = url.substringAfter("products/")
        bucket.delete(path)
    }

    //select
    suspend fun getProducts(): List<ProductDto> = productTable.select().decodeList<ProductDto>()

    suspend fun getProductById(documentId: Int): ProductDto =
        productTable.select {
            filter {
                eq("id", documentId)
            }
        }.decodeSingle<ProductDto>()




    //Flow SELECT PRODUCTS
    fun observeProducts(): Flow<List<ProductDto>> =
        productTable.selectAsFlow(ProductDto::id)


    fun observeProduct(id: Int): Flow<ProductDto> = productTable.selectSingleValueAsFlow(
        ProductDto::id
    ) {
        eq("id", id)
    }


    suspend fun deleteById(documentId: Int) {
        productTable.delete {
            filter {
                eq("id", documentId)
            }
        }
    }


    suspend fun updateProduct(product: ProductDto) {
        productTable.update(product) {
            filter {
                eq("id", product.id)
            }
        }
    }
}