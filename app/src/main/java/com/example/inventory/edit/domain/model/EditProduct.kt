package com.example.inventory.edit.domain.model

import android.net.Uri

data class EditProduct(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val amount: String,
    val stock: Int,
    val minimumStock: Int,
    val localImage: Uri?,
    val remoteImage: String
)