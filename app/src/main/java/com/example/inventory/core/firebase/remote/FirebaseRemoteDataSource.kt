package com.example.inventory.core.firebase.remote

import com.example.inventory.core.firebase.dto.ProductDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    //crear producto
    suspend fun create(productDto: ProductDto) {
        firestore.collection("Products").add(productDto).await()
    }

    //Mostrar lista de productos
    fun observeProducts(): Flow<List<ProductDto>> {
        return callbackFlow {
            val registration = firestore.collection("Products")
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        close(e)
                        return@addSnapshotListener
                    }

                    if (snapshots == null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    val products = try {

                        snapshots.toObjects(ProductDto::class.java)
                    } catch (
                        e: Exception
                    ) {
                        close(e)
                        return@addSnapshotListener
                    }

                    trySend(products)
                }

            awaitClose { registration.remove() }
        }
    }

    //Detalle del producto
    fun observeProduct(documentId: String): Flow<ProductDto> {
        return callbackFlow {
            val registration =
                firestore
                    .collection("Products")
                    .document(documentId)
                    .addSnapshotListener { snapshot, exception ->
                        if (exception != null) {
                            close(exception)
                            return@addSnapshotListener
                        }

                        if (snapshot == null || !snapshot.exists()) {
                            close(NoSuchElementException("Documento con id: $documentId no fue encontrado"))
                            return@addSnapshotListener
                        }

                        val product = snapshot.toObject(ProductDto::class.java)

                        if (product != null) {
                            trySend(product)
                        }
                    }

            awaitClose { registration.remove() }

        }
    }

    //Ver producto para editar
    suspend fun getProductById(documentId: String): ProductDto {
        val snapshot =
            firestore
                .collection("Products")
                .document(documentId)
                .get()
                .await()

        return snapshot.toObject(ProductDto::class.java)
            ?: throw NoSuchElementException("Documento con id $documentId no fue encontrado")

    }

    //Actualizar producto editado
    suspend fun updateProduct(product: ProductDto) {
        val update = mapOf(
            "name" to product.name,
            "category" to product.category,
            "description" to product.description,
            "amount" to product.amount,
            "stock" to product.stock,
            "minimumStock" to product.minimumStock,
            "urlImg" to product.imageUrl
        )

        firestore
            .collection("Products")
            .document(product.id.toString())
            .update(update)
            .await()

    }

    //Eliminar producto
    suspend fun deleteById(documentId: String) {
        firestore.collection("Products")
            .document(documentId)
            .delete()
            .await()
    }
}