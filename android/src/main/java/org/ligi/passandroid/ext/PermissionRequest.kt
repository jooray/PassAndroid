package org.ligi.passandroid.ext

import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

/**
 * Runtime permission request on the AndroidX Activity Result API (replaces permissions-dispatcher).
 * Create it as an activity property, so it is registered before the activity starts.
 */
class PermissionRequest internal constructor(private val activity: ComponentActivity, private val permission: String) {

    private var onGranted: () -> Unit = {}
    private var onDenied: () -> Unit = {}

    private val launcher: ActivityResultLauncher<String> =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) onGranted() else onDenied()
        }

    fun request(onDenied: () -> Unit = {}, onGranted: () -> Unit) {
        if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_GRANTED) {
            onGranted()
            return
        }
        this.onGranted = onGranted
        this.onDenied = onDenied
        launcher.launch(permission)
    }
}

fun ComponentActivity.permissionRequest(permission: String) = PermissionRequest(this, permission)
