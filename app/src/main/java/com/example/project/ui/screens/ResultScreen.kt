package com.example.project.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.ui.text.style.TextDecoration
import com.example.project.ui.components.BinChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import com.example.project.ui.voice.VoiceGuidanceManager
import com.example.project.ai.WasteResult
import com.example.project.data.model.BinType
import com.example.project.ui.components.RicDetectionCard
import com.example.project.ui.components.RicReferenceBottomSheet

@Composable
fun ResultScreen(
    wasteResult: WasteResult,
    onScanAnotherClick: () -> Unit,
    onWrongBinClick: (BinType) -> Unit,
    onShareClick: () -> Unit,
    onDeconstructionBonusEarned: () -> Unit = {},
    onHelpfulClick: () -> Unit = {},
    showMilestonePrompt: Boolean = false,
    onMilestoneRate: (Int) -> Unit = {},
    onMilestoneDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showCorrectionDialog by remember { mutableStateOf(false) }
    var showRicSheet by remember { mutableStateOf(false) }
    var checkedPartIndices by remember(wasteResult) { mutableStateOf(setOf<Int>()) }
    var bonusGranted by remember(wasteResult) { mutableStateOf(false) }
    var feedbackState by remember(wasteResult.id) { mutableStateOf<String?>(null) }

    val voiceManager = remember(context) { VoiceGuidanceManager(context) }
    val isSpeaking by voiceManager.isSpeaking.collectAsState()
    val currentLang by voiceManager.currentLanguage.collectAsState()

    DisposableEffect(voiceManager) {
        onDispose {
            voiceManager.stopSpeaking()
        }
    }

    // Physical haptic confirmation on scan completion
    LaunchedEffect(wasteResult) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    if (showCorrectionDialog) {
        CorrectionDialog(
            currentBin = wasteResult.binType,
            onDismiss = { showCorrectionDialog = false },
            onSubmitCorrection = { newBinType ->
                onWrongBinClick(newBinType)
                feedbackState = "Corrected to ${newBinType.binName} • Learned!"
                showCorrectionDialog = false
            }
        )
    }

    if (showRicSheet) {
        RicReferenceBottomSheet(
            initialCode = wasteResult.ricDetection?.ricCode,
            onDismiss = { showRicSheet = false }
        )
    }

    val binColor = wasteResult.binType.color

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Dynamic Ambient Glow from Target Bin Color
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            binColor.copy(alpha = 0.28f),
                            binColor.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 40 })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Category Subtitle Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(binColor.copy(alpha = 0.15f))
                        .border(1.dp, binColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(binColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SWM 2016 CLASSIFIED",
                        color = binColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hero Destination Card (Vibrant target bin banner)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            brush = Brush.horizontalGradient(
                                listOf(binColor.copy(alpha = 0.6f), binColor.copy(alpha = 0.15f))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Large glowing circular bin icon
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(binColor)
                                    .border(3.dp, binColor.copy(alpha = 0.35f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = wasteResult.binType.icon,
                                    contentDescription = wasteResult.binType.binName,
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = "DISPOSE IN",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = binColor,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = wasteResult.binType.binName,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Recyclability & Type Badge
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (wasteResult.isRecyclable) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Recycling,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Recyclable",
                                        color = Color(0xFF2E7D32),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFEEEEEE))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color(0xFF616161),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Non-Recyclable",
                                        color = Color(0xFF616161),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = wasteResult.binType.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Voice Guidance Player Card (English & Hindi TTS)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, binColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSpeaking) binColor else binColor.copy(alpha = 0.15f))
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeDown,
                                    contentDescription = "Voice Guidance",
                                    tint = if (isSpeaking) Color.White else binColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isSpeaking) "Speaking Guidance..." else "Voice Guidance",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isSpeaking) "Tap active badge to stop" else "Listen in English or Hindi",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // English TTS Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSpeaking && currentLang == "en") binColor
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        if (isSpeaking && currentLang == "en") {
                                            voiceManager.stopSpeaking()
                                        } else {
                                            voiceManager.speakWasteGuidance(
                                                wasteResult.itemName,
                                                wasteResult.binType,
                                                "en"
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "EN",
                                    color = if (isSpeaking && currentLang == "en") Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Hindi TTS Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSpeaking && currentLang == "hi") binColor
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        if (isSpeaking && currentLang == "hi") {
                                            voiceManager.stopSpeaking()
                                        } else {
                                            voiceManager.speakWasteGuidance(
                                                wasteResult.itemName,
                                                wasteResult.binType,
                                                "hi"
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "हिंदी",
                                    color = if (isSpeaking && currentLang == "hi") Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Identified Item & Confidence Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "IDENTIFIED ITEM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp
                            )

                            if (wasteResult.isOfflineGuess) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFFF3E0))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFFF57C00),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "On-Device ML",
                                        fontSize = 11.sp,
                                        color = Color(0xFFE65100),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = wasteResult.itemName,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Confidence meter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = { wasteResult.confidence },
                                strokeCap = StrokeCap.Round,
                                color = binColor,
                                trackColor = binColor.copy(alpha = 0.18f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${(wasteResult.confidence * 100).toInt()}% Match",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Composite Waste Deconstruction Checklist Card
                if (wasteResult.deconstructionParts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))

                    val allChecked = checkedPartIndices.size == wasteResult.deconstructionParts.size

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (allChecked) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (allChecked) 2.dp else 1.dp,
                                color = if (allChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(20.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Checklist,
                                        contentDescription = "Checklist",
                                        tint = if (allChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Deconstruction Checklist",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (allChecked) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = "${checkedPartIndices.size}/${wasteResult.deconstructionParts.size} Sorted",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (allChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Separate individual components for zero-contamination recycling.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Checklist Progress Indicator
                            LinearProgressIndicator(
                                progress = { checkedPartIndices.size.toFloat() / wasteResult.deconstructionParts.size },
                                strokeCap = StrokeCap.Round,
                                color = if (allChecked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Deconstruction Parts Checklist
                            wasteResult.deconstructionParts.forEachIndexed { index, part ->
                                val isPartChecked = checkedPartIndices.contains(index)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isPartChecked) Color.White.copy(alpha = 0.5f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            checkedPartIndices = if (isPartChecked) {
                                                checkedPartIndices - index
                                            } else {
                                                checkedPartIndices + index
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Checkbox(
                                        checked = isPartChecked,
                                        onCheckedChange = { checked ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            checkedPartIndices = if (checked) {
                                                checkedPartIndices + index
                                            } else {
                                                checkedPartIndices - index
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = part.targetBin.color,
                                            checkmarkColor = Color.White
                                        )
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = part.partName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            textDecoration = if (isPartChecked) TextDecoration.LineThrough else TextDecoration.None,
                                            color = if (isPartChecked) Color.Gray else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${part.material} • ${part.instruction}",
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    BinChip(binType = part.targetBin)
                                }

                                if (index < wasteResult.deconstructionParts.size - 1) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }

                            if (allChecked) {
                                LaunchedEffect(wasteResult, allChecked) {
                                    if (!bonusGranted) {
                                        bonusGranted = true
                                        onDeconstructionBonusEarned()
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFC8E6C9))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "🎉 Awesome! All components segregated properly. +15 Eco-Points earned!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                }
                            }
                        }
                    }
                }

                // RIC Plastic Resin Code (♳–♹) Recognition Card
                wasteResult.ricDetection?.let { ricDetection ->
                    Spacer(modifier = Modifier.height(14.dp))
                    RicDetectionCard(
                        ricDetection = ricDetection,
                        onCompareCodesClick = { showRicSheet = true }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // AI Reasoning Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFFFBC02D),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Why this bin?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = wasteResult.reason,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Campus Preparation & Disposal Tips Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Campus Prep & Action Tips",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = wasteResult.disposalTip,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Low Confidence Warning Notice + Feedback Prompt
                if (wasteResult.confidence < 0.6f) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFE65100),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Low detection confidence. Verify signage or tap Wrong Bin below to teach SortIt.",
                                fontSize = 12.sp,
                                color = Color(0xFFE65100),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick AI Accuracy Feedback Strip
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (feedbackState != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = feedbackState!!,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Was this bin accurate?",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            feedbackState = "Thanks! Marked AI classification accurate."
                                            onHelpfulClick()
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.ThumbUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        },
                                        label = { Text("Accurate", fontSize = 12.sp) }
                                    )
                                    FilterChip(
                                        selected = false,
                                        onClick = { showCorrectionDialog = true },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.ThumbDown,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        },
                                        label = { Text("Wrong", fontSize = 12.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Smart Milestone Micro-Feedback Prompt (triggered once after >= 5 scans)
                if (showMilestonePrompt) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Enjoying SortIt at LPU?",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(onClick = onMilestoneDismiss) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("Later", fontSize = 12.sp)
                                }
                            }
                            Text(
                                text = "Tap a star to rate your experience:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                (1..5).forEach { stars ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onMilestoneRate(stars) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFF57C00),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        },
                                        label = { Text("$stars", fontSize = 12.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Primary CTA: Scan Next Item
                Button(
                    onClick = onScanAnotherClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(imageVector = Icons.Default.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scan Next Item",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Actions: Correction & Share
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { showCorrectionDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(text = "Wrong Bin?", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "I just correctly segregated '${wasteResult.itemName}' into the ${wasteResult.binType.binName} using SortIt! 🌿 Clean Campus India."
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Eco Impact"))
                            onShareClick()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Share", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun CorrectionDialog(
    currentBin: BinType,
    onDismiss: () -> Unit,
    onSubmitCorrection: (BinType) -> Unit
) {
    var selectedBin by remember { mutableStateOf<BinType?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Suggest Correction",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                Text(
                    text = "Which bin does this item actually belong to on your campus?",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(BinType.entries.filter { it != currentBin }) { bin ->
                        FilterChip(
                            selected = selectedBin == bin,
                            onClick = { selectedBin = bin },
                            label = { Text(bin.binName.split("/").first().trim(), fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedBin?.let { onSubmitCorrection(it) } },
                enabled = selectedBin != null
            ) {
                Text("Update Bin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview
@Composable
fun ResultScreenPreview() {
    Surface {
        ResultScreen(
            wasteResult = WasteResult(
                itemName = "Cafeteria Coffee Cup",
                binType = BinType.DRY_RECYCLABLE,
                confidence = 0.96f,
                reason = "This is a composite item with multiple separable components.",
                disposalTip = "Separate lid, sleeve, and cup into their respective bins.",
                isRecyclable = true,
                deconstructionParts = listOf(
                    com.example.project.ai.WasteDeconstructionPart(
                        partName = "Plastic Sipper Lid",
                        material = "Polypropylene (PP #5)",
                        targetBin = BinType.DRY_RECYCLABLE,
                        instruction = "Rinse residue and drop in Blue bin."
                    ),
                    com.example.project.ai.WasteDeconstructionPart(
                        partName = "Cardboard Heat Sleeve",
                        material = "Kraft Cardboard",
                        targetBin = BinType.DRY_RECYCLABLE,
                        instruction = "Flatten and drop in Blue bin."
                    ),
                    com.example.project.ai.WasteDeconstructionPart(
                        partName = "Wax-lined Paper Cup",
                        material = "Polyethylene-lined Paper",
                        targetBin = BinType.NON_RECYCLABLE,
                        instruction = "Plastic lining prevents pulping; discard in Black bin."
                    )
                )
            ),
            onScanAnotherClick = {},
            onWrongBinClick = {},
            onShareClick = {}
        )
    }
}
