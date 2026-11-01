package com.example.inventory.detail.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.inventory.core.composables.InventoryAsyncImage
import com.example.inventory.core.composables.InventoryButton
import com.example.inventory.detail.ui.composable.InventoryDialog
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    productId: Int,
    viewModel: DetailViewModel = koinViewModel(
        key = "detail_$productId"
    ) {
        parametersOf(productId)
    },
    navigateToEditScreen: (Int) -> Unit,
    navigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.content) {
        if (uiState.content is DetailContent.Deleted) {
            navigateToHome()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = navigateToHome) { }
                }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            DetailScreenContent(
                uiState = uiState,
                onEditClicked = navigateToEditScreen,
                onDeleteClicked = { viewModel.onShowDialogChanged(true) }
            )
        }
    }

    if (uiState.showDialog) {
        InventoryDialog(
            onConfirm = {
                viewModel.deleteProduct((uiState.content as DetailContent.Detail).detail.imageUrl)
                viewModel.onShowDialogChanged(false)
            },
            onDismiss = { viewModel.onShowDialogChanged(false) }
        )
    }
}

@Composable
fun DetailScreenContent(
    uiState: DetailUiState,
    onEditClicked: (Int) -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (val content = uiState.content) {
        is DetailContent.Detail -> {
            Column(
                modifier = modifier,
            ) {
                InventoryAsyncImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape = MaterialTheme.shapes.medium)
                        .weight(1f),
                    data = content.detail.imageUrl,
                    contentScale = ContentScale.Crop
                )

                Text(content.detail.name)
                Text(content.detail.category)
                Text(content.detail.description)
                Text(content.detail.amount)
                Text(content.detail.stock.toString())
                Text(content.detail.minimumStock.toString())

                ButtonContent(
                    modifier = Modifier.fillMaxWidth(),
                    onEditClicked = { onEditClicked(content.detail.documentId) },
                    onDeleteClicked = onDeleteClicked
                )
            }
        }

        is DetailContent.Error -> Log.d("DetailScreen-LOG", "Error: ${content.msg}")
        else -> Unit
    }
}

@Composable
fun ButtonContent(
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InventoryButton(
            modifier = Modifier.weight(1f),
            value = "Editar",
            onClick = onEditClicked
        )

        InventoryButton(
            modifier = Modifier.weight(1f),
            value = "Eliminar",
            onClick = onDeleteClicked
        )

    }
}