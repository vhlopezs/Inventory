package com.example.inventory.detail.domain.model

data class Product(
    val documentId: Int,
    val name: String,
    val category: String,
    val description: String,
    val amount: String,
    val stock: Int,
    val minimumStock: Int,
    val imageUrl: String,
    val isAvailable: Boolean
)
