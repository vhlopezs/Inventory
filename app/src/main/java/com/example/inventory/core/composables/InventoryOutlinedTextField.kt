package com.example.inventory.core.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun InventoryOutlinedTextField(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    onValueChanged: (String) -> Unit,
    isError: Boolean = false,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChanged(it) },
        label = {
            Text(text = label)
        },
        isError = isError,
        supportingText = supportingText?.let { { Text(text = it) } },
        modifier = modifier,
        shape = MaterialTheme.shapes.medium
    )
}