
package com.example.inventory.create.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScreen(
    viewModel: CreateViewModel = koinViewModel(),
    navigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Camara
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let {
                viewModel.onImageSelected(it)
            }
        }
    }

    // Galeria
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { image ->
            viewModel.onImageSelected(image)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.content) {
        when (val content = uiState.content) {
            is CreateContent.Success -> navigateToHome()

            is CreateContent.Error -> {
                Log.e(
                    "Inventory-LOG",
                    "CreateScreen: Error: ${content.msg}"
                )
            }

            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CREAR") },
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
                .padding(horizontal = 10.dp)
        ) {
            CreateScreenContent(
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
                isLoading = uiState.isLoading,
                onSaveClicked = viewModel::onSaveProduct,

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
fun CreateScreenContent(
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

    imageUri: Uri,
    isLoading: Boolean,
    onCameraClicked: () -> Unit,
    onGalleryClicked: () -> Unit,
    onSaveClicked: () -> Unit,

    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        item {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                InventoryOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    onValueChanged = onNameChanged,
                    label = "Nombre",
                    isError = isNameError,
                    supportingText = supportingNameText
                )

                Spacer(Modifier.height(5.dp))

                InventoryDropDownMenu(
                    modifier = Modifier.fillMaxWidth(),
                    selectedCategory = category,
                    onCategorySelected = onCategoryChanged,
                    label = "Selecciona una categoria",
                    isCategoryError = isCategoryError,
                    supportingCategoryText = supportingCategoryText
                )

                InventoryOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = description,
                    onValueChanged = onDescriptionChanged,
                    label = "Descripcion",
                    isError = isDescriptionError,
                    supportingText = supportingDescriptionText
                )

                InventoryOutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = amount,
                    onValueChanged = onAmountChanged,
                    label = "Precio",
                    isError = isAmountError,
                    supportingText = supportingAmountText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    InventoryOutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = stock,
                        onValueChanged = onStockChanged,
                        label = "Stock",
                        isError = isStockError,
                        supportingText = supportingStockText
                    )

                    InventoryOutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = minimumStock,
                        onValueChanged = onMinimumStockChanged,
                        label = "Stock minimo",
                        isError = isMinimumStockError,
                        supportingText = supportingMinimumStockText
                    )
                }
            }
        }

        item {
            ImageContentSelector(
                onCameraClicked = onCameraClicked,
                onGalleryClicked = onGalleryClicked,
                imageUri = imageUri,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = { if (!isLoading) onSaveClicked() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    MaterialTheme.colorScheme.primary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        strokeWidth = 3.dp
                    )
                } else {
                    Text(
                        text = "GUARDAR",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ImageContentSelector(
    onCameraClicked: () -> Unit,
    onGalleryClicked: () -> Unit,
    imageUri: Uri,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {

        Text(
            text = "Imagen del producto",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            InventoryButton(
                value = "Camera",
                onClick = onCameraClicked,
                modifier = Modifier.weight(1f),
                imageVector = Icons.Default.Camera,
                colors = IconButtonDefaults.iconButtonColors(
                    MaterialTheme.colorScheme.primaryContainer
                )
            )

            InventoryButton(
                value = "Galeria",
                onClick = onGalleryClicked,
                modifier = Modifier.weight(1f),
                imageVector = Icons.Default.ImageSearch,
                colors = IconButtonDefaults.iconButtonColors(
                    MaterialTheme.colorScheme.primaryContainer
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            InventoryAsyncImage(
                data = imageUri,
                contentScale = ContentScale.Crop,
                modifier = Modifier.clip(
                    shape = MaterialTheme.shapes.medium
                )
            )
        }
    }
}
