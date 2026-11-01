package com.example.inventory.core.supabase.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateProductDto(
    val name: String? = null,
    val category: String? = null,
    val description: String? = null,
    val amount: Double? = null,
    val stock: Int? = null,
    val minimumStock: Int? = null,
    val imageUrl: String? = null,
)
