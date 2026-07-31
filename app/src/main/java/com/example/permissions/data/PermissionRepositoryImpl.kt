package com.example.permissions.data

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PermissionRepositoryImpl : PermissionRepository {

    private val requestedHistory = mutableMapOf<PermissionType, Boolean>()

    private val _permissionsState = MutableStateFlow(getInitialPermissionList())
    override val permissionsState: StateFlow<List<PermissionItem>> = _permissionsState.asStateFlow()

    override fun checkAndRefreshPermissions(context: Context, activity: Activity?) {
        _permissionsState.update { currentList ->
            currentList.map { item ->
                val resolvedPermissions = getPermissionsForType(item.type)
                val isGranted = resolvedPermissions.isNotEmpty() && resolvedPermissions.all { perm ->
                    ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
                }

                val newState = if (isGranted) {
                    PermissionState.Granted
                } else if (activity != null) {
                    val shouldShowRationale = resolvedPermissions.any { perm ->
                        ActivityCompat.shouldShowRequestPermissionRationale(activity, perm)
                    }
                    val wasRequestedBefore = requestedHistory[item.type] == true

                    when {
                        shouldShowRationale -> PermissionState.RationaleRequired
                        wasRequestedBefore -> PermissionState.PermanentlyDenied
                        else -> PermissionState.Denied
                    }
                } else {
                    item.state
                }

                item.copy(
                    permissions = resolvedPermissions,
                    state = newState
                )
            }
        }
    }

    override fun onPermissionResult(
        context: Context,
        activity: Activity?,
        type: PermissionType,
        grantResults: Map<String, Boolean>
    ) {
        requestedHistory[type] = true

        val allGranted = grantResults.isNotEmpty() && grantResults.values.all { it }
        val resolvedPermissions = getPermissionsForType(type)

        val newState = if (allGranted) {
            PermissionState.Granted
        } else if (activity != null) {
            val shouldShowRationale = resolvedPermissions.any { perm ->
                ActivityCompat.shouldShowRequestPermissionRationale(activity, perm)
            }
            if (shouldShowRationale) {
                PermissionState.RationaleRequired
            } else {
                PermissionState.PermanentlyDenied
            }
        } else {
            PermissionState.PermanentlyDenied
        }

        _permissionsState.update { currentList ->
            currentList.map { item ->
                if (item.type == type) {
                    item.copy(state = newState)
                } else {
                    item
                }
            }
        }
    }

    override fun getAppSettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun getPermissionsForType(type: PermissionType): List<String> {
        return when (type) {
            PermissionType.CAMERA -> listOf(Manifest.permission.CAMERA)
            PermissionType.LOCATION -> listOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            PermissionType.STORAGE -> PermissionUtils.getStoragePermissions()
            PermissionType.NOTIFICATIONS -> PermissionUtils.getNotificationPermissions()
            PermissionType.CONTACTS -> listOf(Manifest.permission.READ_CONTACTS)
        }
    }

    private fun getInitialPermissionList(): List<PermissionItem> {
        return listOf(
            PermissionItem(
                type = PermissionType.CAMERA,
                title = "Camera Permission",
                description = "Required to capture photos and scan QR codes.",
                rationaleMessage = "Camera access is needed so you can take photos and upload documents within the app.",
                permissions = listOf(Manifest.permission.CAMERA)
            ),
            PermissionItem(
                type = PermissionType.LOCATION,
                title = "Location Permissions",
                description = "Required for geotagging and finding nearby places.",
                rationaleMessage = "Location permissions (Fine & Coarse) enable automatic location detection for nearby services.",
                permissions = listOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            ),
            PermissionItem(
                type = PermissionType.STORAGE,
                title = "Storage / Media Access",
                description = "Required to save and retrieve photos, documents, and videos.",
                rationaleMessage = "Storage and media access is required to download and access files on your device.",
                permissions = PermissionUtils.getStoragePermissions()
            ),
            PermissionItem(
                type = PermissionType.NOTIFICATIONS,
                title = "Push Notifications",
                description = "Required to deliver instant alerts and updates.",
                rationaleMessage = "Notifications keep you updated on critical events and status changes.",
                permissions = PermissionUtils.getNotificationPermissions()
            ),
            PermissionItem(
                type = PermissionType.CONTACTS,
                title = "Contacts Access",
                description = "Required to invite friends and sync contacts.",
                rationaleMessage = "Contacts access lets you connect with your friends directly from the app.",
                permissions = listOf(Manifest.permission.READ_CONTACTS)
            )
        )
    }
}
