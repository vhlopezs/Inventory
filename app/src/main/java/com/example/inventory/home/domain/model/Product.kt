package com.example.inventory.home.domain.model

data class Product(
    val documentId: Int,
    val name: String,
    val category: String,
    val amount: String,
    val stock: Int,
    val minimumStock: Int,
    val imageUrl: String
)
