package com.example.project.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScannerHudOverlay(
    isFlashEnabled: Boolean,
    onToggleFlash: () -> Unit,
    onPickGallery: () -> Unit,
    onCaptureClick: () -> Unit,
    isOfflineMode: Boolean = false,
    onOpenRicGuide: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val infiniteTransition = rememberInfiniteTransition(label = "hudTransition")

    // Laser scanning bar animation (moves up and down)
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserProgress"
    )

    // Breathing glow animation for corner brackets
    val bracketAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bracketAlpha"
    )

    // Pulse dot for AI Ready
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val frameWidth = maxWidth * 0.76f
        val frameHeight = maxHeight * 0.44f

        // Center Viewfinder with Corner Accents & Laser Scan Line
        Box(
            modifier = Modifier
                .size(width = frameWidth, height = frameHeight)
                .align(Alignment.Center)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 4.dp.toPx()
                val cornerLength = 32.dp.toPx()
                val cornerRadius = 14.dp.toPx()
                val bracketColor = Color(0xFF00E676).copy(alpha = bracketAlpha)

                // 1. Top-Left Corner
                val tlPath = Path().apply {
                    moveTo(0f, cornerLength)
                    lineTo(0f, cornerRadius)
                    quadraticTo(0f, 0f, cornerRadius, 0f)
                    lineTo(cornerLength, 0f)
                }
                drawPath(tlPath, color = bracketColor, style = Stroke(width = strokeWidth))

                // 2. Top-Right Corner
                val trPath = Path().apply {
                    moveTo(size.width - cornerLength, 0f)
                    lineTo(size.width - cornerRadius, 0f)
                    quadraticTo(size.width, 0f, size.width, cornerRadius)
                    lineTo(size.width, cornerLength)
                }
                drawPath(trPath, color = bracketColor, style = Stroke(width = strokeWidth))

                // 3. Bottom-Left Corner
                val blPath = Path().apply {
                    moveTo(0f, size.height - cornerLength)
                    lineTo(0f, size.height - cornerRadius)
                    quadraticTo(0f, size.height, cornerRadius, size.height)
                    lineTo(cornerLength, size.height)
                }
                drawPath(blPath, color = bracketColor, style = Stroke(width = strokeWidth))

                // 4. Bottom-Right Corner
                val brPath = Path().apply {
                    moveTo(size.width - cornerLength, size.height)
                    lineTo(size.width - cornerRadius, size.height)
                    quadraticTo(size.width, size.height, size.width, size.height - cornerRadius)
                    lineTo(size.width, size.height - cornerLength)
                }
                drawPath(brPath, color = bracketColor, style = Stroke(width = strokeWidth))

                // Subtle inner grid border
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.08f),
                    size = size,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = 1.dp.toPx())
                )

                // 5. Animated Laser Scan Line with neon gradient
                val laserY = size.height * laserProgress
                val laserHeight = 24.dp.toPx()

                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF00E676).copy(alpha = 0.28f),
                            Color(0xFF00E676).copy(alpha = 0.85f),
                            Color.Transparent
                        ),
                        startY = (laserY - laserHeight).coerceAtLeast(0f),
                        endY = (laserY + laserHeight).coerceAtMost(size.height)
                    ),
                    topLeft = Offset(4.dp.toPx(), (laserY - laserHeight).coerceAtLeast(0f)),
                    size = Size(size.width - 8.dp.toPx(), laserHeight * 2)
                )

                // Sharp bright laser core line
                drawLine(
                    color = Color.White.copy(alpha = 0.9f),
                    start = Offset(6.dp.toPx(), laserY),
                    end = Offset(size.width - 6.dp.toPx(), laserY),
                    strokeWidth = 2.dp.toPx()
                )
            }

            // Central Helper Text
            Text(
                text = "Center waste item here",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }

        // Top Glassmorphic HUD Bar
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp)
                .align(Alignment.TopCenter)
        ) {
            // Live AI / Offline ML Kit Status Indicator Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (isOfflineMode) Color(0xFFE65100).copy(alpha = 0.85f)
                        else Color.Black.copy(alpha = 0.55f)
                    )
                    .border(
                        1.dp,
                        if (isOfflineMode) Color(0xFFFFB74D) else Color.White.copy(alpha = 0.15f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(if (isOfflineMode) Color(0xFFFFE082) else Color(0xFF00E676))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isOfflineMode) {
                        "Offline Mode • On-Device ML Kit Active"
                    } else {
                        "AI VISION ACTIVE"
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (isOfflineMode) 0.2.sp else 1.sp
                )
            }

            // Flashlight Toggle Button with Gold glow when active
            val flashInteraction = remember { MutableInteractionSource() }
            val isFlashPressed by flashInteraction.collectIsPressedAsState()

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .scale(if (isFlashPressed) 0.92f else 1f)
                    .clip(CircleShape)
                    .background(
                        if (isFlashEnabled) Color(0xFFFBC02D).copy(alpha = 0.35f)
                        else Color.Black.copy(alpha = 0.55f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isFlashEnabled) Color(0xFFFBC02D) else Color.White.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = flashInteraction,
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleFlash()
                    }
            ) {
                Icon(
                    imageVector = if (isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = "Flash Toggle",
                    tint = if (isFlashEnabled) Color(0xFFFFD600) else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Bottom Capture Controls & Floating Dock
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp)
                .align(Alignment.BottomCenter)
        ) {
            // Hint prompt above shutter
            Text(
                text = "Point at item or ♳–♹ packaging symbol • Tap to scan",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                // Gallery Picker Button
                val galleryInteraction = remember { MutableInteractionSource() }
                val isGalleryPressed by galleryInteraction.collectIsPressedAsState()

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .scale(if (isGalleryPressed) 0.90f else 1f)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable(
                            interactionSource = galleryInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPickGallery()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Upload Photo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Shutter Capture Button (Concentric Animated Rings)
                val shutterInteraction = remember { MutableInteractionSource() }
                val isShutterPressed by shutterInteraction.collectIsPressedAsState()

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(86.dp)
                        .scale(if (isShutterPressed) 0.92f else 1f)
                        .clip(CircleShape)
                        .border(3.5.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(
                            interactionSource = shutterInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCaptureClick()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = "Capture Photo",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                // RIC Plastic Code (♳-♹) Quick Scanner/Lookup Button
                val ricInteraction = remember { MutableInteractionSource() }
                val isRicPressed by ricInteraction.collectIsPressedAsState()

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .scale(if (isRicPressed) 0.90f else 1f)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable(
                            interactionSource = ricInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenRicGuide()
                        }
                ) {
                    Text(
                        text = "♳",
                        color = Color(0xFF00E676),
                        fontSize = 24.sp
                    )
                }
            }
        }
    }
}
