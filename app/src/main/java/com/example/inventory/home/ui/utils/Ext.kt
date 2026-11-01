package com.example.inventory.home.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.inventory.home.domain.model.StockStatus

fun getStockStatus(stock: Int, minimumStock: Int): StockStatus {
    val warningThreshold = minimumStock * 1.5

    return when {
        stock < minimumStock -> StockStatus.CRITICAL
        stock <= warningThreshold -> StockStatus.WARNING
        else -> StockStatus.HEALTHY
    }
}

@Composable
fun StockStatus.toColor(): Color {
    return when (this) {
        StockStatus.CRITICAL -> Color.Red
        StockStatus.WARNING -> Color.Yellow
        StockStatus.HEALTHY -> Color.Green
    }

}