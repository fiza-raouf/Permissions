package com.example.permissions.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.permissions.data.PermissionItem

@Composable
fun AppSettingsDialog(
    item: PermissionItem,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "App Settings"
            )
        },
        title = {
            Text(text = "Permission Disabled in Settings")
        },
        text = {
            Text(
                text = "The ${item.title} has been permanently denied or disabled. " +
                        "Please grant permission manually from Application Settings to use this feature."
            )
        },
        confirmButton = {
            TextButton(onClick = onOpenSettings) {
                Text(text = "Open Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}
