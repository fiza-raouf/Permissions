package com.example.permissions.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.StateFlow

interface PermissionRepository {
    val permissionsState: StateFlow<List<PermissionItem>>

    fun checkAndRefreshPermissions(context: Context, activity: Activity? = null)
    
    fun onPermissionResult(
        context: Context,
        activity: Activity?,
        type: PermissionType,
        grantResults: Map<String, Boolean>
    )

    fun getAppSettingsIntent(context: Context): Intent
}
