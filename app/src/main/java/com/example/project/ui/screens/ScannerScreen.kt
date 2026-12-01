package com.example.project.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.project.ui.components.CameraPreviewView
import com.example.project.ui.components.ImageUtils
import com.example.project.ui.components.PermissionRationaleDialog

@Composable
fun ScannerScreen(
    onPhotoCaptured: (Bitmap) -> Unit,
    isOfflineMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var showPermissionDialog by remember { mutableStateOf(false) }
    var isPermanentlyDenied by remember { mutableStateOf(false) }
    var isFlashEnabled by remember { mutableStateOf(false) }
    var showRicSheet by remember { mutableStateOf(false) }

    val imageCapture = remember { ImageCapture.Builder().build() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            showPermissionDialog = true
            isPermanentlyDenied = true
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bitmap = ImageUtils.loadDownscaledBitmapFromUri(context, it)
            if (bitmap != null) {
                onPhotoCaptured(bitmap)
            } else {
                Toast.makeText(context, "Could not load selected photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showPermissionDialog) {
        PermissionRationaleDialog(
            isPermanentlyDenied = isPermanentlyDenied,
            onGrantPermissionClick = {
                permissionLauncher.launch(Manifest.permission.CAMERA)
                showPermissionDialog = false
            },
            onDismissClick = {
                showPermissionDialog = false
            }
        )
    }

    if (showRicSheet) {
        com.example.project.ui.components.RicReferenceBottomSheet(
            onDismiss = { showRicSheet = false }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasCameraPermission) {
            CameraPreviewView(
                imageCapture = imageCapture,
                isFlashEnabled = isFlashEnabled,
                modifier = Modifier.fillMaxSize()
            )

            // Modern Animated Camera HUD with Sci-Fi Reticle & Haptics
            com.example.project.ui.components.ScannerHudOverlay(
                isFlashEnabled = isFlashEnabled,
                onToggleFlash = { isFlashEnabled = !isFlashEnabled },
                onPickGallery = { galleryLauncher.launch("image/*") },
                isOfflineMode = isOfflineMode,
                onOpenRicGuide = { showRicSheet = true },
                onCaptureClick = {
                    ImageUtils.capturePhoto(
                        context = context,
                        imageCapture = imageCapture,
                        onPhotoCaptured = onPhotoCaptured,
                        onError = { exc ->
                            Toast.makeText(
                                context,
                                "Capture failed: ${exc.localizedMessage}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            )
        } else {
            // Permission Rationale Placeholder View
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Camera Permission Needed",
                    color = Color.White,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Grant camera permission to scan and classify campus waste items.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
fun ScannerScreenPreview() {
    Surface {
        ScannerScreen(onPhotoCaptured = {})
    }
}
