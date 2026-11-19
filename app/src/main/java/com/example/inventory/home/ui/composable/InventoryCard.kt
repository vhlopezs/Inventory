package com.example.inventory.home.ui.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventory.core.composables.InventoryAsyncImage
import com.example.inventory.home.domain.model.Product
import com.example.inventory.home.domain.model.StockStatus
import com.example.inventory.home.ui.utils.getStockStatus
import com.example.inventory.home.ui.utils.toColor

@Composable
fun InventoryCard(
    product: Product,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val status = getStockStatus(product.stock, product.minimumStock)
    Card(
        modifier = modifier.height(130.dp),
        onClick = { onClick(product.documentId) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InventoryAsyncImage(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(shape = MaterialTheme.shapes.medium),
                data = product.imageUrl,
                contentScale = ContentScale.Crop
            )

            ProductInformationContent(
                modifier = Modifier.weight(1f),
                name = product.name,
                category = product.category,
                stock = product.stock
            )

            PriceContent(
                modifier = Modifier.weight(1f),
                amount = product.amount
            )

            StockStatusIndicator(status = status)

        }
    }
}

@Composable
fun StockStatusIndicator(
    status: StockStatus,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(status.toColor())
    )
}

@Composable
fun PriceContent(
    amount: String,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier,
        text = amount
    )
}

@Composable
fun ProductInformationContent(
    name: String,
    category: String,
    stock: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name, fontWeight = FontWeight.Bold, fontSize = 15.sp
        )

        Text(
            text = category, fontSize = 13.sp
        )

        Text(
            text = stock.toString(), fontSize = 13.sp
        )
    }
}