package com.example.permissions.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.permissions.data.PermissionItem

@Composable
fun PermissionRationaleDialog(
    item: PermissionItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Permission Rationale"
            )
        },
        title = {
            Text(text = "Permission Required: ${item.title}")
        },
        text = {
            Text(text = item.rationaleMessage)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Grant Permission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}
