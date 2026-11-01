package com.example.inventory.home.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    val supabase by viewModel.uiEven.collectAsStateWithLifecycle(initialValue = HomeContent.Idle)

    LaunchedEffect(supabase) {
        when(val content = supabase) {
            HomeContent.Empty -> Log.d("AppLog", "Empty")
            is HomeContent.Error -> Log.d("AppLog", "Error: ${content.msg}")
            HomeContent.Idle -> Log.d("AppLog", "Idle")
            is HomeContent.Products -> Log.d("AppLog", "${content.products}")
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToCreateScreen,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background
            ) { }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            HomeScreenContent(
                uiState = uiState,
                supabase = supabase,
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
    supabase: HomeContent
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            IndicatorContent(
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

            is HomeContent.Error -> {}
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
            value = query,
            onValueChanged = onQueryChanged,
            label = "Buscar"
        )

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
            value = totalStock
        )

        StockIndicator(
            title = "Disponible",
            value = availableStock
        )

        StockIndicator(
            title = "Stock bajo",
            value = minimumStock
        )
    }
}

@Composable
fun StockIndicator(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title)
            Text(value.toString())
        }
    }
}