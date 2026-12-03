package com.example.inventory.create.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.create.domain.model.CreateProduct
import com.example.inventory.create.domain.usecase.CreateProductUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateUiState(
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
    val localUri: Uri = Uri.EMPTY,
    val content: CreateContent = CreateContent.Idle
)

sealed interface CreateContent {
    data object Idle : CreateContent
    data object Success : CreateContent
    data class Error(val msg: String) : CreateContent
}

class CreateViewModel(
    private val createProductUseCase: CreateProductUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateUiState())
    val uiState: StateFlow<CreateUiState> = _uiState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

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

    fun onSaveProduct() {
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

        saveProduct()
    }

    private fun requiredFieldError(value: String): String? =
        if (value.isBlank()) "Campo Requerido" else null

    private fun requiredUriError(uri: Uri): Boolean = uri == Uri.EMPTY

    private fun saveProduct() {
        _uiState.update { it.copy(isLoading = true) }

        val state = uiState.value
        val newProduct = CreateProduct(
            name = state.name,
            category = state.category,
            description = state.description,
            amount = state.amount,
            stock = state.stock.toInt(),
            minimumStock = state.minimumStock.toInt(),
            imageUri = state.localUri
        )

        viewModelScope.launch {
            createProductUseCase(product = newProduct)
                .onSuccess {
                    _uiState.update { CreateUiState(content = CreateContent.Success) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false, content = CreateContent.Error(
                                msg = e.message ?: "Unknow Error"
                            )
                        )
                    }
                }
        }
    }

}