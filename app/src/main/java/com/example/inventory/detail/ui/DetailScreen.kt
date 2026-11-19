package com.example.inventory.detail.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier.Companion
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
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
                    IconButton(onClick = navigateToHome) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Atrás"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(12.dp)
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
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                InventoryAsyncImage(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(shape = MaterialTheme.shapes.medium)
                        .align(Alignment.CenterHorizontally),
                    data = content.detail.imageUrl,
                    contentScale = ContentScale.Crop
                )

                InventoryHorizontalDivider()
                Text(text = "Nombre: ${content.detail.name}")
                InventoryHorizontalDivider()
                Text("Categoria: ${content.detail.category}")
                InventoryHorizontalDivider()
                Text("Descripción: ${content.detail.description}")
                InventoryHorizontalDivider()
                Text("Precio: ${content.detail.amount}")
                InventoryHorizontalDivider()
                Text("Existencia: ${content.detail.stock}")
                InventoryHorizontalDivider()
                Text("Existencia minima: ${content.detail.minimumStock}")
                InventoryHorizontalDivider()

                Spacer(Modifier.height(10.dp))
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
fun InventoryHorizontalDivider(
) {
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.onSurface
    )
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
            onClick = onEditClicked,
            imageVector = Icons.Default.Edit,
            colors = IconButtonDefaults.iconButtonColors(Color.Green)
        )

        InventoryButton(
            modifier = Modifier.weight(1f),
            value = "Eliminar",
            onClick = onDeleteClicked,
            imageVector = Icons.Default.Delete,
            colors = IconButtonDefaults.iconButtonColors(Color.Red)
        )

    }
}