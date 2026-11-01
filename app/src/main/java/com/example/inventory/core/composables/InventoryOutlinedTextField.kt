package com.example.inventory.core.composables

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun InventoryOutlinedTextField(
    value: String,
    label: String,
    onValueChanged: (String) -> Unit,
    isError: Boolean = false,
    supportingText: String? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChanged(it) },
        label = {
            Text(text = label)
        },
        isError = isError,
        supportingText = supportingText?.let { { Text(text = it) } },
        modifier = modifier
    )
}