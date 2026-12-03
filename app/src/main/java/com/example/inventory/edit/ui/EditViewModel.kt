package com.example.inventory.edit.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.edit.domain.model.EditProduct
import com.example.inventory.edit.domain.usecase.GetProductByIdUseCase
import com.example.inventory.edit.domain.usecase.UpdateProductUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val isLoading: Boolean = false,
    val name: String = "",
    val nameError: String? = null,
    val category: String = "",
    val categoryError: String? = null,
    val description: String = "",
    val descriptionError: String? = null,
    val amount: String = "",
    val amountError: String? = null,
    val stock: String = "",
    val stockError: String? = null,
    val minimumStock: String = "",
    val minimumStockError: String? = null,
    val localUri: Uri? = Uri.EMPTY,
    val remoteImgUrl: String = "",
    val content: EditContent = EditContent.Idle
)

sealed interface EditContent {
    data object Idle : EditContent
    data object Success : EditContent

    data object Edited : EditContent
    data class Error(val msg: String) : EditContent
}


class EditViewModel(
    private val productId: Int,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val updateProductUseCase: UpdateProductUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    init {
        loadProduct()
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onCategoryChanged(value: String) {
        _uiState.update { it.copy(category = value) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onAmountChanged(value: String) {
        _uiState.update { it.copy(amount = value) }
    }

    fun onStockChanged(value: String) {
        _uiState.update { it.copy(stock = value) }
    }

    fun onMinimumStockChanged(value: String) {
        _uiState.update { it.copy(minimumStock = value) }
    }

    fun onImageSelected(uri: Uri) {
        _uiState.update { it.copy(localUri = uri) }
    }

    private fun loadProduct() = viewModelScope.launch {
        getProductByIdUseCase(productId = productId)
            .onSuccess { product ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        name = product.name,
                        category = product.category,
                        description = product.description,
                        amount = product.amount,
                        stock = product.stock.toString(),
                        minimumStock = product.minimumStock.toString(),
                        remoteImgUrl = product.imageUrl,
                        localUri = null,
                        content = EditContent.Success
                    )
                }
                Log.d("EditViewModel", "GetProductById: $product")


            }
            .onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        content = EditContent.Error(exception.message ?: "Unknown Error")
                    )
                }
            }

    }

    fun onSaveChanges() {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                nameError = requiredFieldError(it.name),
                categoryError = requiredFieldError(it.category),
                descriptionError = requiredFieldError(it.description),
                amountError = requiredFieldError(it.amount),
                stockError = requiredFieldError(it.stock),
                minimumStockError = requiredFieldError(it.minimumStock)
            )
        }

        val state = _uiState.value
        val hasErros = listOf(
            state.nameError,
            state.categoryError,
            state.descriptionError,
            state.amountError,
            state.stockError,
            state.minimumStockError
        ).any { it != null }

        val hasImageError = requiredUriError(state.localUri)
        if (hasImageError) {
            viewModelScope.launch {
                _snackbarMessage.emit("La imagen es obligatoria")
            }
        }

        if (hasErros || hasImageError) return

        saveChanges()
    }

    private fun requiredFieldError(value: String): String? =
        if (value.isBlank()) "Campo Requerido" else null

    private fun requiredUriError(uri: Uri?): Boolean = uri == Uri.EMPTY

    private fun saveChanges() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }

        val state = uiState.value
        val newProduct = EditProduct(
            id = productId,
            name = state.name,
            category = state.category,
            description = state.description,
            amount = state.amount,
            stock = state.stock.toInt(),
            minimumStock = state.minimumStock.toInt(),
            localImage = state.localUri,
            remoteImage = state.remoteImgUrl
        )


        updateProductUseCase(newProduct)
            .onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        content = EditContent.Edited
                    )
                }
                Log.d("EditViewModel-LOG", "Edited: $newProduct")
            }
            .onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false, content = EditContent.Error(e.message ?: "Unknown Error")
                    )
                }
            }

    }
}