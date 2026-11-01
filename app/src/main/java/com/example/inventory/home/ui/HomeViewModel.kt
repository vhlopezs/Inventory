package com.example.inventory.home.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.home.domain.model.Product
import com.example.inventory.home.domain.model.ProductCategory
import com.example.inventory.home.domain.usecase.GetProductsUseCase
import com.example.inventory.home.domain.usecase.ObserveProductsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val totalStock: Int = 0,
    val availableStock: Int = 0,
    val minimumStock: Int = 0,
    val query: String = "",
    val categorySelected: String = ProductCategory.TODOS.label,
    val content: HomeContent = HomeContent.Idle
)

sealed interface HomeContent {
    data object Idle : HomeContent
    data object Empty : HomeContent
    data class Products(val products: List<Product>) : HomeContent
    data class Error(val msg: String) : HomeContent
}

class HomeViewModel(
    private val observeProductsUseCase: ObserveProductsUseCase,
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var allProducts: List<Product> = emptyList()

    private val _uiEvent = MutableSharedFlow<HomeContent>()
    val uiEven = _uiEvent.asSharedFlow()

    private val reload = MutableStateFlow(0)
//    val supabaseContent: StateFlow<HomeContent> = reload
//        .flatMapLatest {
//            flow {
//                val products = getProductsUseCase()
//                products
//                    .onSuccess { data ->
//                        if (!data.isEmpty()) {
//                            emit(HomeContent.Products(products = data))
//                        } else {
//                            emit(HomeContent.Empty)
//                        }
//                    }
//                    .onFailure { }
//            }
//                .catch { e ->
//                    emit(HomeContent.Error(e.message ?: "Unknown Error"))
//                }
//        }
//        .stateIn(
//            viewModelScope,
//            SharingStarted.WhileSubscribed(5_000),
//            initialValue = HomeContent.Idle
//        )

    init {
//        viewModelScope.launch {
//            getProductsUseCase()
//                .onSuccess { data ->
//                    if (!data.isEmpty()) {
//                        _uiEvent.emit(HomeContent.Products(products = data))
//                    } else {
//                        _uiEvent.emit(HomeContent.Empty)
//                    }
//                }
//                .onFailure { e ->
//                    _uiEvent.emit(HomeContent.Error(e.message ?: "Unknown Error"))
//                }
//        }
        observeProducts()
    }

    fun onQueryChanged(value: String) {
        _uiState.update { it.copy(isLoading = true, query = value) }
        applyFilters()
    }

    fun onCategoryChanged(value: String) {
        _uiState.update { it.copy(isLoading = true, categorySelected = value) }
        applyFilters()
    }

    private fun observeProducts() {
        _uiState.update { it.copy(isLoading = true) }

        observeProductsUseCase().onEach { result ->
            result
                .onSuccess { products ->
                    _uiState.update {
                        it.copy(
                            totalStock = products.size,
                            availableStock = products.count { product -> product.stock > product.minimumStock },
                            minimumStock = products.count { product -> product.stock <= product.minimumStock },
                        )
                    }
                    allProducts = products
                    applyFilters()
                    Log.d("HomeViewModel-LOG", "UI State: ${_uiState.value}")
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            content = HomeContent.Error(e.message ?: "Unknown Error")
                        )
                    }
                }
        }.launchIn(viewModelScope)

    }


    private fun applyFilters() {
        val state = _uiState.value

        val filtered = allProducts.filter { product ->
            val matchesQuery = product.name.contains(state.query, ignoreCase = true)

            val matchesCategory =
                state.categorySelected == ProductCategory.TODOS.label || product.category == state.categorySelected

            matchesQuery && matchesCategory
        }

        _uiState.update {
            it.copy(
                isLoading = false,
                content = if (filtered.isEmpty()) {
                    HomeContent.Empty
                } else {
                    HomeContent.Products(filtered)
                }
            )
        }
    }
}