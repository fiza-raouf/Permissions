package com.example.permissions.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.permissions.data.PermissionItem
import com.example.permissions.data.PermissionRepository
import com.example.permissions.data.PermissionRepositoryImpl
import com.example.permissions.data.PermissionState
import com.example.permissions.data.PermissionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PermissionUiState(
    val permissions: List<PermissionItem> = emptyList(),
    val activeRationaleItem: PermissionItem? = null,
    val activeSettingsItem: PermissionItem? = null,
    val activeRequestType: PermissionType? = null,
    val snackbarMessage: String? = null
)

class PermissionViewModel(
    private val repository: PermissionRepository = PermissionRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PermissionUiState())
    val uiState: StateFlow<PermissionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.permissionsState.collect { itemList ->
                _uiState.update { currentState ->
                    currentState.copy(permissions = itemList)
                }
            }
        }
    }

    fun refreshPermissions(context: Context, activity: Activity?) {
        repository.checkAndRefreshPermissions(context, activity)
    }

    fun requestPermission(item: PermissionItem) {
        when (item.state) {
            is PermissionState.RationaleRequired -> {
                _uiState.update { it.copy(activeRationaleItem = item) }
            }
            is PermissionState.PermanentlyDenied -> {
                _uiState.update { it.copy(activeSettingsItem = item) }
            }
            else -> {
                _uiState.update { it.copy(activeRequestType = item.type) }
            }
        }
    }

    fun onRationaleConfirmed(item: PermissionItem) {
        _uiState.update {
            it.copy(
                activeRationaleItem = null,
                activeRequestType = item.type
            )
        }
    }

    fun dismissRationale() {
        _uiState.update { it.copy(activeRationaleItem = null) }
    }

    fun dismissSettingsDialog() {
        _uiState.update { it.copy(activeSettingsItem = null) }
    }

    fun clearActiveRequestType() {
        _uiState.update { it.copy(activeRequestType = null) }
    }

    fun onPermissionResult(
        context: Context,
        activity: Activity?,
        type: PermissionType,
        grantResults: Map<String, Boolean>
    ) {
        repository.onPermissionResult(context, activity, type, grantResults)
        clearActiveRequestType()

        val allGranted = grantResults.isNotEmpty() && grantResults.values.all { it }
        if (allGranted) {
            _uiState.update {
                it.copy(snackbarMessage = "Permission granted for ${type.name.lowercase().replaceFirstChar { char -> char.uppercase() }}!")
            }
        }
    }

    fun openAppSettings(context: Context) {
        dismissSettingsDialog()
        val intent = repository.getAppSettingsIntent(context)
        context.startActivity(intent)
    }

    fun onFeatureAction(item: PermissionItem) {
        if (item.state is PermissionState.Granted) {
            val featureName = when (item.type) {
                PermissionType.CAMERA -> "Camera opened! Capturing photo..."
                PermissionType.LOCATION -> "Fetching location: 37.7749° N, 122.4194° W"
                PermissionType.STORAGE -> "Accessing local gallery & storage files..."
                PermissionType.NOTIFICATIONS -> "Sending test push notification!"
                PermissionType.CONTACTS -> "Syncing 142 contacts successfully!"
            }
            _uiState.update { it.copy(snackbarMessage = featureName) }
        } else {
            requestPermission(item)
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
