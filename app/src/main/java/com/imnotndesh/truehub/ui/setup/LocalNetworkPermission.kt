package com.imnotndesh.truehub.ui.setup

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns

/** Android 17 (API 37) blocks local network access until [Manifest.permission.ACCESS_LOCAL_NETWORK] is granted. */
fun localNetworkPermissionNeeded(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN

/**
 * Explains why TrueHub needs local network access and asks for it. [onResolved] is called once the
 * permission is granted, or when the user chooses to continue without it.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LocalNetworkPermissionDialog(onResolved: () -> Unit) {
    val context = LocalContext.current
    val permission = rememberPermissionState(Manifest.permission.ACCESS_LOCAL_NETWORK)
    var asked by rememberSaveable { mutableStateOf(false) }
    val granted = permission.status.isGranted

    LaunchedEffect(granted) {
        if (granted) onResolved()
    }

    val denied = asked && !granted

    AlertDialog(
        onDismissRequest = {},
        icon = {
            Icon(
                imageVector = Icons.Default.Dns,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Allow local network access") },
        text = {
            Text(
                if (denied) {
                    "Without local network access TrueHub can't reach your TrueNAS server on this network. " +
                        "You can turn it on in Settings > Apps > TrueHub > Permissions > Nearby devices."
                } else {
                    "TrueHub connects to your TrueNAS server on your local network. Android 17 blocks that " +
                        "unless you allow it. Nothing is shared outside your network."
                }
            )
        },
        confirmButton = {
            if (denied) {
                Button(onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                }) { Text("Open settings") }
            } else {
                Button(onClick = {
                    asked = true
                    permission.launchPermissionRequest()
                }) { Text("Allow") }
            }
        },
        dismissButton = {
            TextButton(onClick = onResolved) {
                Text(if (denied) "Continue anyway" else "Not now")
            }
        }
    )
}
