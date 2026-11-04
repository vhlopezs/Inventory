package com.example.inventory.home.ui

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.inventory.core.composables.InventoryOutlinedTextField
import com.example.inventory.home.domain.model.ProductCategory
import com.example.inventory.home.ui.composable.InventoryCard
import com.example.inventory.home.ui.composable.InventoryHomeDropDownMenu
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    navigateToCreateScreen: () -> Unit,
    navigateToDetailScreen: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToCreateScreen,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "+")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(10.dp)
        ) {
            HomeScreenContent(
                uiState = uiState,
                onQueryChanged = viewModel::onQueryChanged,
                onCategoryChanged = viewModel::onCategoryChanged,
                onProductSelected = navigateToDetailScreen
            )
        }
    }
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onQueryChanged: (String) -> Unit,
    onCategoryChanged: (String) -> Unit,
    onProductSelected: (Int) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            IndicatorContent(
                modifier = Modifier.fillMaxWidth(),
                totalStock = uiState.totalStock,
                availableStock = uiState.availableStock,
                minimumStock = uiState.minimumStock
            )

        }



        item {
            SearchContent(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(),
                query = uiState.query,
                onQueryChanged = onQueryChanged,
                category = ProductCategory.entries.find { it.label == uiState.categorySelected },
                onCategoryChanged = onCategoryChanged
            )
        }

        when (val supabase = uiState.content) {
            is HomeContent.Products -> {
                items(
                    items = supabase.products,
                    key = { product -> product.documentId }
                ) { product ->
                    InventoryCard(
                        modifier = Modifier.fillMaxWidth(),
                        product = product,
                        onClick = onProductSelected
                    )
                }


            }

            is HomeContent.Empty -> {
                item { Text(text = "No se han encontrado productos") }
            }

            is HomeContent.Error -> Log.d("HomeScreen-LOG", "Error: ${supabase.msg}")
            else -> Unit

        }
    }
}

@Composable
fun SearchContent(
    query: String,
    onQueryChanged: (String) -> Unit,
    category: ProductCategory?,
    onCategoryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        InventoryOutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = query,
            onValueChanged = onQueryChanged,
            label = "Buscar"
        )

        Spacer(modifier = Modifier.height(10.dp))

        InventoryHomeDropDownMenu(
            modifier = Modifier.fillMaxWidth(),
            selectedCategory = category,
            onCategorySelected = onCategoryChanged,
            label = "Seleccione una categoria"
        )


    }
}

@Composable
fun IndicatorContent(
    totalStock: Int,
    availableStock: Int,
    minimumStock: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StockIndicator(
            title = "Total",
            value = totalStock,
            modifier = Modifier
                .weight(1f),
            colorText = Color.Blue
        )

        StockIndicator(
            title = "Disponible",
            value = availableStock,
            modifier = Modifier
                .weight(1f),
            colorText = Color.Green
        )

        StockIndicator(
            title = "Stock bajo",
            value = minimumStock,
            modifier = Modifier
                .weight(1f),
            colorText = Color.Red
        )
    }
}

@Composable
fun StockIndicator(
    modifier: Modifier = Modifier,
    title: String,
    value: Int,
    colorText: Color = Color.Unspecified,
) {
    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium
            )
            .height(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = colorText, fontSize = 12.sp)
            Text(value.toString(), color = colorText, fontSize = 20.sp)
        }
    }
}