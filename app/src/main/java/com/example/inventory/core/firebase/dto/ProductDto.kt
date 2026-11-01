package com.example.inventory.core.firebase.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Int,
    val name: String? = null,
    val category: String? = null,
    val description: String? = null,
    val amount: Double? = null,
    val stock: Int? = null,
    val minimumStock: Int? = null,
    val imageUrl: String? = null,
    @SerialName("created_at")val createAt: String? = null
)
