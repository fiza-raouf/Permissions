package com.example.permissions.data

import android.Manifest
import android.os.Build

enum class PermissionType {
    CAMERA,
    LOCATION,
    STORAGE,
    NOTIFICATIONS,
    CONTACTS
}

sealed interface PermissionState {
    object Granted : PermissionState
    object Denied : PermissionState
    object RationaleRequired : PermissionState
    object PermanentlyDenied : PermissionState
}

data class PermissionItem(
    val type: PermissionType,
    val title: String,
    val description: String,
    val rationaleMessage: String,
    val permissions: List<String>,
    val state: PermissionState = PermissionState.Denied
)

object PermissionUtils {
    /**
     * Resolves storage permissions dynamically depending on Android API Level.
     */
    fun getStoragePermissions(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    /**
     * Resolves notification permission for API 33+ (Tiramisu).
     */
    fun getNotificationPermissions(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }
    }
}
