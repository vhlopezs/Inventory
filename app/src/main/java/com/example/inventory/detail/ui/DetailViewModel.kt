package com.example.inventory.detail.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.detail.domain.model.Product
import com.example.inventory.detail.domain.usecase.DeleteProductUseCase
import com.example.inventory.detail.domain.usecase.ObserveProductByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = false,
    val showDialog: Boolean = false,
    val content: DetailContent = DetailContent.Idle
)

sealed interface DetailContent {
    data object Idle : DetailContent
    data class Detail(val detail: Product) : DetailContent

    data object Deleted : DetailContent
    data class Error(val msg: String) : DetailContent
}

class DetailViewModel(
    private val productId: Int,
    private val observeProductByIdUseCase: ObserveProductByIdUseCase,
    private val deleteProductUseCase: DeleteProductUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        observeProduct()
    }

    fun onShowDialogChanged(status: Boolean) {
        _uiState.update { it.copy(showDialog = status) }
    }

    private fun observeProduct() {
        observeProductByIdUseCase(productId).onEach { result ->
            result
                .onSuccess { product ->
                    _uiState.update {
                        it.copy(isLoading = false, content = DetailContent.Detail(product))
                    }

                    Log.d("DetailViewModel-LOG", "observeProduct: $product")
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            content = DetailContent.Error(exception.message ?: "Unknown Error")
                        )
                    }
                }
        }.launchIn(viewModelScope)
    }

    fun deleteProduct(imageUrl: String) = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        deleteProductUseCase(productId, imageUrl)
            .onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false, content = DetailContent.Deleted
                    )
                }
            }
            .onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        content = DetailContent.Error(e.message ?: "Unknown Error")
                    )
                }
            }


    }

}