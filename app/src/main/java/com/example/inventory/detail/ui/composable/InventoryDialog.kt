package com.example.inventory.detail.ui.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material3.Card
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.inventory.core.composables.InventoryButton

@Composable
fun InventoryDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Desea eliminar este producto?", fontWeight = FontWeight.Bold)

                Text(
                    text = "Esta acción no se puede deshacer",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )


                Row(
                    modifier = Modifier
                        .fillMaxWidth().padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InventoryButton(
                        value = "Cancelar",
                        fontSize = 12.sp,
                        onClick = onDismiss,
                        imageVector = Icons.Default.NotInterested,
                        modifier = Modifier.weight(1f),
                        colors = IconButtonDefaults.iconButtonColors(MaterialTheme.colorScheme.primaryContainer)
                    )

                    Spacer(Modifier.width(5.dp))
                    InventoryButton(
                        value = "Eliminar",
                        fontSize = 12.sp,
                        onClick = onConfirm,
                        imageVector = Icons.Default.Delete,
                        modifier = Modifier.weight(1f),
                        colors = IconButtonDefaults.iconButtonColors(MaterialTheme.colorScheme.primaryContainer)
                    )
                }
            }
        }
    }
}