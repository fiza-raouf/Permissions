package com.example.permissions.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.permissions.data.PermissionItem
import com.example.permissions.data.PermissionState
import com.example.permissions.data.PermissionType

@Composable
fun PermissionCard(
    item: PermissionItem,
    onRequestClick: () -> Unit,
    onFeatureClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = getPermissionIcon(item.type),
                        contentDescription = item.title,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    PermissionStateBadge(state = item.state)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val buttonText = when (item.state) {
                    is PermissionState.Granted -> "Granted ✓"
                    is PermissionState.RationaleRequired -> "Grant Permission"
                    is PermissionState.PermanentlyDenied -> "App Settings"
                    is PermissionState.Denied -> "Request Permission"
                }

                val isGranted = item.state is PermissionState.Granted

                OutlinedButton(
                    onClick = onRequestClick,
                    modifier = Modifier.weight(1f),
                    colors = if (isGranted) {
                        ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF2E7D32)
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    }
                ) {
                    Text(text = buttonText, fontSize = 13.sp)
                }

                Button(
                    onClick = onFeatureClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Test Feature", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun PermissionStateBadge(state: PermissionState) {
    val (backgroundColor, textColor, label, icon) = when (state) {
        is PermissionState.Granted -> Quadruple(
            Color(0xFFE8F5E9),
            Color(0xFF1B5E20),
            "Granted",
            Icons.Default.CheckCircle
        )
        is PermissionState.RationaleRequired -> Quadruple(
            Color(0xFFFFF3E0),
            Color(0xFFE65100),
            "Rationale Needed",
            Icons.Default.Info
        )
        is PermissionState.PermanentlyDenied -> Quadruple(
            Color(0xFFFFEBEE),
            Color(0xFFB71C1C),
            "Permanently Denied",
            Icons.Default.Settings
        )
        is PermissionState.Denied -> Quadruple(
            Color(0xFFECEFF1),
            Color(0xFF37474F),
            "Denied",
            Icons.Default.Warning
        )
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

private fun getPermissionIcon(type: PermissionType): ImageVector {
    return when (type) {
        PermissionType.CAMERA -> Icons.Default.CameraAlt
        PermissionType.LOCATION -> Icons.Default.LocationOn
        PermissionType.STORAGE -> Icons.Default.Folder
        PermissionType.NOTIFICATIONS -> Icons.Default.Notifications
        PermissionType.CONTACTS -> Icons.Default.Contacts
    }
}
