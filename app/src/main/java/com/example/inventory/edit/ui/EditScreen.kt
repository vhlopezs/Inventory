
package com.example.inventory.edit.ui

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.inventory.core.composables.InventoryAsyncImage
import com.example.inventory.core.composables.InventoryButton
import com.example.inventory.core.composables.InventoryDropDownMenu
import com.example.inventory.core.composables.InventoryOutlinedTextField
import com.example.inventory.core.domain.model.ProductCategory
import com.example.inventory.create.data.utils.createImageCaptureUri
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    productId: Int,
    viewModel: EditViewModel = koinViewModel(
        key = "edit_$productId"
    ) {
        parametersOf(productId)
    },
    navigateToDetail: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var pendingCameraUri by remember {
        mutableStateOf<Uri?>(null)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // Cámara
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let {
                viewModel.onImageSelected(it)
            }
        }
    }

    // Galería
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            viewModel.onImageSelected(it)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.content) {
        when (val content = uiState.content) {
            is EditContent.Edited -> navigateToDetail()

            is EditContent.Error -> {
                Log.e(
                    "Inventory-LOG",
                    "EditScreen: Error: ${content.msg}"
                )
            }

            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("EDITAR")
                },
                navigationIcon = {
                    IconButton(onClick = navigateToDetail) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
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
                .padding(10.dp)
        ) {
            EditScreenContent(
                name = uiState.name,
                onNameChanged = viewModel::onNameChanged,
                isNameError = uiState.nameError != null,
                supportingNameText = uiState.nameError,

                category = ProductCategory.entries.find {
                    it.label == uiState.category
                },
                onCategoryChanged = viewModel::onCategoryChanged,
                isCategoryError = uiState.categoryError != null,
                supportingCategoryText = uiState.categoryError,

                description = uiState.description,
                onDescriptionChanged = viewModel::onDescriptionChanged,
                isDescriptionError = uiState.descriptionError != null,
                supportingDescriptionText = uiState.descriptionError,

                amount = uiState.amount,
                onAmountChanged = viewModel::onAmountChanged,
                isAmountError = uiState.amountError != null,
                supportingAmountText = uiState.amountError,

                stock = uiState.stock,
                onStockChanged = viewModel::onStockChanged,
                isStockError = uiState.stockError != null,
                supportingStockText = uiState.stockError,

                minimumStock = uiState.minimumStock,
                onMinimumStockChanged = viewModel::onMinimumStockChanged,
                isMinimumStockError = uiState.minimumStockError != null,
                supportingMinimumStockText = uiState.minimumStockError,

                imageUri = uiState.localUri,
                remoteImage = uiState.remoteImgUrl,
                isLoading = uiState.isLoading,

                onEditClicked = viewModel::onSaveChanges,

                onCameraClicked = {
                    val uri = context.createImageCaptureUri()
                    pendingCameraUri = uri
                    cameraLauncher.launch(uri)
                },

                onGalleryClicked = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },

                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
fun EditScreenContent(
    name: String,
    isNameError: Boolean,
    supportingNameText: String?,
    onNameChanged: (String) -> Unit,

    category: ProductCategory?,
    isCategoryError: Boolean,
    supportingCategoryText: String?,
    onCategoryChanged: (String) -> Unit,

    description: String,
    isDescriptionError: Boolean,
    supportingDescriptionText: String?,
    onDescriptionChanged: (String) -> Unit,

    amount: String,
    isAmountError: Boolean,
    supportingAmountText: String?,
    onAmountChanged: (String) -> Unit,

    stock: String,
    isStockError: Boolean,
    supportingStockText: String?,
    onStockChanged: (String) -> Unit,

    minimumStock: String,
    isMinimumStockError: Boolean,
    supportingMinimumStockText: String?,
    onMinimumStockChanged: (String) -> Unit,

    imageUri: Uri?,
    remoteImage: String,
    isLoading: Boolean,

    onCameraClicked: () -> Unit,
    onGalleryClicked: () -> Unit,
    onEditClicked: () -> Unit,

    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        item {
            InventoryOutlinedTextField(
                value = name,
                onValueChanged = onNameChanged,
                label = "Nombre",
                isError = isNameError,
                supportingText = supportingNameText,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            InventoryDropDownMenu(
                modifier = Modifier.fillMaxWidth(),
                selectedCategory = category,
                onCategorySelected = onCategoryChanged,
                label = "Selecciona una categoria",
                isCategoryError = isCategoryError,
                supportingCategoryText = supportingCategoryText
            )
        }

        item {
            InventoryOutlinedTextField(
                value = description,
                onValueChanged = onDescriptionChanged,
                label = "Descripcion",
                isError = isDescriptionError,
                supportingText = supportingDescriptionText,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            InventoryOutlinedTextField(
                value = amount,
                onValueChanged = onAmountChanged,
                label = "Precio",
                isError = isAmountError,
                supportingText = supportingAmountText,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            StockRow(
                stock = stock,
                isStockError = isStockError,
                isMinimumStockError = isMinimumStockError,
                supportingStockText = supportingStockText,
                minimumStock = minimumStock,
                onMinimumStockChanged = onMinimumStockChanged,
                onStockChanged = onStockChanged,
                supportingMinimumStockText = supportingMinimumStockText,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(Modifier.height(10.dp))

            ImageSection(
                imageUri = imageUri,
                remoteImage = remoteImage,
                onGalleryClicked = onGalleryClicked,
                onCameraClicked = onCameraClicked,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(Modifier.height(10.dp))

            InventoryButton(
                value = "Editar",
                onClick = onEditClicked,
                imageVector = Icons.Default.Edit,
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = IconButtonDefaults.iconButtonColors(
                    MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
fun StockRow(
    stock: String,
    isStockError: Boolean,
    supportingStockText: String?,
    onStockChanged: (String) -> Unit,

    minimumStock: String,
    isMinimumStockError: Boolean,
    supportingMinimumStockText: String?,
    onMinimumStockChanged: (String) -> Unit,

    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InventoryOutlinedTextField(
            value = stock,
            onValueChanged = onStockChanged,
            label = "Stock",
            isError = isStockError,
            supportingText = supportingStockText,
            modifier = Modifier.weight(1f)
        )

        InventoryOutlinedTextField(
            value = minimumStock,
            onValueChanged = onMinimumStockChanged,
            label = "Stock mínimo",
            isError = isMinimumStockError,
            supportingText = supportingMinimumStockText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ImageSection(
    modifier: Modifier = Modifier,
    imageUri: Uri?,
    remoteImage: String,
    onCameraClicked: () -> Unit,
    onGalleryClicked: () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Seleccione una imagen",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InventoryAsyncImage(
                data = imageUri ?: remoteImage,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(MaterialTheme.shapes.medium)
            )

            ImageContentSelector(
                onCameraClicked = onCameraClicked,
                onGalleryClicked = onGalleryClicked,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ImageContentSelector(
    modifier: Modifier = Modifier,
    onCameraClicked: () -> Unit,
    onGalleryClicked: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        InventoryButton(
            value = "Cámara",
            onClick = onCameraClicked,
            imageVector = Icons.Default.Camera,
            modifier = Modifier.fillMaxWidth(),
            colors = IconButtonDefaults.iconButtonColors(
                MaterialTheme.colorScheme.primaryContainer
            )
        )

        InventoryButton(
            value = "Galería",
            onClick = onGalleryClicked,
            imageVector = Icons.Default.Image,
            modifier = Modifier.fillMaxWidth(),
            colors = IconButtonDefaults.iconButtonColors(
                MaterialTheme.colorScheme.primaryContainer
            )
        )
    }
}
