package com.example.project.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun PermissionRationaleDialog(
    isPermanentlyDenied: Boolean,
    onGrantPermissionClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismissClick,
        title = {
            Text(text = if (isPermanentlyDenied) "Camera Access Required" else "Camera Permission Needed")
        },
        text = {
            Text(
                text = if (isPermanentlyDenied) {
                    "Camera permission was permanently denied. Please open Settings to grant camera access so SortIt can identify waste items."
                } else {
                    "SortIt needs camera access to take a photo of your waste item and tell you which bin it goes in."
                }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isPermanentlyDenied) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    } else {
                        onGrantPermissionClick()
                    }
                }
            ) {
                Text(text = if (isPermanentlyDenied) "Open Settings" else "Grant Permission")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismissClick) {
                Text(text = "Cancel")
            }
        }
    )
}
