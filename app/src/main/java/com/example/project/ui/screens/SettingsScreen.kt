package com.example.project.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.project.data.model.AppFeedbackCategory
import com.example.project.data.model.AppFeedbackEntry
import com.example.project.data.model.BinIssueReport
import com.example.project.data.model.LpuStudentProfile
import com.example.project.notifications.EcoStreakNotifier
import com.example.project.ui.SettingsViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun SettingsScreen(
    onOpenLpuSignIn: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isOfflineModeOnly by viewModel.forceOfflineMode.collectAsState()
    val isAnalyticsEnabled by viewModel.analyticsEnabled.collectAsState()
    val darkModeOverride by viewModel.darkModeOverride.collectAsState()
    val isStreakReminderEnabled by viewModel.streakReminderEnabled.collectAsState()
    val studentProfile by viewModel.studentProfile.collectAsState()
    val aiHelpfulCount by viewModel.aiHelpfulCount.collectAsState()
    val aiCorrectedCount by viewModel.aiCorrectedCount.collectAsState()
    val appFeedbackCount by viewModel.appFeedbackCount.collectAsState()
    val appFeedbackEntries by viewModel.appFeedbackEntries.collectAsState()
    val binIssueReports by viewModel.binIssueReports.collectAsState()
    val isDarkTheme = darkModeOverride ?: isSystemInDarkTheme()

    var pendingTestReminder by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setStreakReminderEnabled(true)
            if (pendingTestReminder) {
                pendingTestReminder = false
                viewModel.sendTestStreakReminder()
                Toast.makeText(context, "Eco-streak reminder sent!", Toast.LENGTH_SHORT).show()
            }
        } else {
            pendingTestReminder = false
            viewModel.setStreakReminderEnabled(false)
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    SettingsContent(
        isOfflineModeOnly = isOfflineModeOnly,
        isAnalyticsEnabled = isAnalyticsEnabled,
        isDarkTheme = isDarkTheme,
        isStreakReminderEnabled = isStreakReminderEnabled,
        studentProfile = studentProfile,
        aiHelpfulCount = aiHelpfulCount,
        aiCorrectedCount = aiCorrectedCount,
        appFeedbackCount = appFeedbackCount,
        appFeedbackEntries = appFeedbackEntries,
        binIssueReports = binIssueReports,
        onOfflineModeChanged = { viewModel.setForceOfflineMode(it) },
        onAnalyticsChanged = { viewModel.setAnalyticsEnabled(it) },
        onDarkThemeChanged = { viewModel.setDarkModeEnabled(it) },
        onOpenLpuSignIn = onOpenLpuSignIn,
        onSignOutToGuest = { viewModel.signOutToGuest() },
        onSubmitAppFeedback = viewModel::submitAppFeedback,
        onStreakReminderChanged = { enabled ->
            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !EcoStreakNotifier.hasNotificationPermission(context)
            ) {
                pendingTestReminder = false
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.setStreakReminderEnabled(enabled)
            }
        },
        onSendTestReminderClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !EcoStreakNotifier.hasNotificationPermission(context)
            ) {
                pendingTestReminder = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.sendTestStreakReminder()
                Toast.makeText(context, "Eco-streak reminder scheduled!", Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    isOfflineModeOnly: Boolean,
    isAnalyticsEnabled: Boolean,
    onOfflineModeChanged: (Boolean) -> Unit,
    onAnalyticsChanged: (Boolean) -> Unit,
    isDarkTheme: Boolean = false,
    onDarkThemeChanged: (Boolean) -> Unit = {},
    isStreakReminderEnabled: Boolean = true,
    onStreakReminderChanged: (Boolean) -> Unit = {},
    onSendTestReminderClick: () -> Unit = {},
    studentProfile: LpuStudentProfile = LpuStudentProfile(),
    onOpenLpuSignIn: () -> Unit = {},
    onSignOutToGuest: () -> Unit = {},
    aiHelpfulCount: Int = 0,
    aiCorrectedCount: Int = 0,
    appFeedbackCount: Int = 0,
    appFeedbackEntries: List<AppFeedbackEntry> = emptyList(),
    binIssueReports: List<BinIssueReport> = emptyList(),
    onSubmitAppFeedback: (rating: Int, category: AppFeedbackCategory, message: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showSubmissionsSheet by remember { mutableStateOf(false) }

    if (showFeedbackDialog) {
        AppFeedbackDialog(
            studentProfile = studentProfile,
            onDismiss = { showFeedbackDialog = false },
            onSubmit = { rating, category, message ->
                onSubmitAppFeedback(rating, category, message)
                Toast.makeText(context, "Thanks! Synced locally & to Firebase.", Toast.LENGTH_SHORT).show()
                showFeedbackDialog = false
            }
        )
    }

    if (showSubmissionsSheet) {
        SubmittedFeedbackBottomSheet(
            appFeedbackEntries = appFeedbackEntries,
            binIssueReports = binIssueReports,
            onDismiss = { showSubmissionsSheet = false }
        )
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings & Privacy",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Appearance / Theme Card (DataStore-backed Dark / Light Toggle)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Appearance",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dark Mode",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Switch between Dark and Light app theme.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onDarkThemeChanged
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Notifications / WorkManager Streak Reminder Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Reminders & Streaks",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Eco-Streak Reminder",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Receive a daily WorkManager notification so you never break your streak.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isStreakReminderEnabled,
                        onCheckedChange = onStreakReminderChanged
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSendTestReminderClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Test Streak Notification")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Privacy & Data",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Force Offline AI Only",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Use on-device ML Kit classifier exclusively without sending photos to cloud AI.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isOfflineModeOnly,
                        onCheckedChange = onOfflineModeChanged
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Anonymous Usage Analytics",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Help improve waste classification accuracy in Indian campus environments.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isAnalyticsEnabled,
                        onCheckedChange = onAnalyticsChanged
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Campus Profile & Optional LPU Student Sign-In Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LPU Student Profile",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFF9800).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (studentProfile.isSignedIn) studentProfile.hostelOrZone else "GUEST",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE65100),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (studentProfile.isSignedIn) {
                                "${studentProfile.name} (${studentProfile.regId})"
                            } else {
                                "Guest Mode • Lovely Professional University"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (studentProfile.isSignedIn) {
                                "${studentProfile.email} • Eco-Impact Streak Synced"
                            } else {
                                "Sign in optionally to show your LPU Reg. ID & Hostel on Home"
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (studentProfile.isSignedIn) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onOpenLpuSignIn,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Update Profile")
                        }
                        TextButton(
                            onClick = onSignOutToGuest,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Switch to Guest")
                        }
                    }
                } else {
                    Button(
                        onClick = onOpenLpuSignIn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("LPU Student Sign-In (Optional)")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Feedback & Support Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Feedback & Support",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "AI checks: $aiHelpfulCount accurate • $aiCorrectedCount corrected • $appFeedbackCount report${if (appFeedbackCount == 1) "" else "s"} sent",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showFeedbackDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Feedback,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send App Feedback")
                }
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = { showSubmissionsSheet = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "View My Submissions (${appFeedbackEntries.size + binIssueReports.size})",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About SortIt",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SortIt v1.0.0 (Build 100)\nAligned with India Solid Waste Management (SWM) Rules 2016.\nConfigured for Lovely Professional University (LPU) Campus.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppFeedbackDialog(
    studentProfile: LpuStudentProfile,
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, category: AppFeedbackCategory, message: String) -> Unit
) {
    val context = LocalContext.current
    var rating by remember { mutableStateOf(5) }
    var category by remember { mutableStateOf(AppFeedbackCategory.SUGGESTION) }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Send App Feedback", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Text(
                    text = "Rate your experience",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { rating = star },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "$star stars",
                                tint = if (star <= rating) Color(0xFFF57C00) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppFeedbackCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.label, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Your feedback or bug details") },
                    placeholder = { Text("Tell us what worked well or what we should improve...") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, category, message) },
                enabled = message.isNotBlank() || rating > 0
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        val zone = if (studentProfile.isSignedIn) studentProfile.hostelOrZone else "Guest"
                        val body = "Rating: $rating/5\nCategory: ${category.label}\nLPU Zone: $zone\nDevice: ${Build.MODEL} (Android ${Build.VERSION.RELEASE})\n\n${message.trim()}"
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:")
                            putExtra(Intent.EXTRA_SUBJECT, "SortIt LPU Feedback (${category.label})")
                            putExtra(Intent.EXTRA_TEXT, body)
                        }
                        try {
                            context.startActivity(Intent.createChooser(emailIntent, "Send Feedback Email"))
                        } catch (_: Exception) {
                            Toast.makeText(context, "No email app found; saved locally instead.", Toast.LENGTH_SHORT).show()
                        }
                        onSubmit(rating, category, message)
                    }
                ) {
                    Text("Email Dev")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmittedFeedbackBottomSheet(
    appFeedbackEntries: List<AppFeedbackEntry>,
    binIssueReports: List<BinIssueReport>,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "My Submitted Feedback & Reports",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Saved locally and synced to Firebase Console (wastesortingapp-8d0cc).",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (appFeedbackEntries.isEmpty() && binIssueReports.isEmpty()) {
                Text(
                    text = "No feedback or bin reports submitted yet.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(appFeedbackEntries, key = { "fb_${it.id}" }) { fb ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "★ ${fb.rating}/5 • ${fb.category.label}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (fb.message.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = fb.message, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dateFormat.format(Date(fb.timestamp)),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(binIssueReports, key = { "bin_${it.id}" }) { report ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${report.issueType.label} • ${report.locationName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (report.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = report.notes, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val gps = if (report.latitude != null && report.longitude != null) {
                                    " • GPS %.4f, %.4f".format(report.latitude, report.longitude)
                                } else {
                                    ""
                                }
                                Text(
                                    text = "${dateFormat.format(Date(report.timestamp))}$gps",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun SettingsScreenPreview() {
    Surface {
        SettingsContent(
            isOfflineModeOnly = false,
            isAnalyticsEnabled = true,
            onOfflineModeChanged = {},
            onAnalyticsChanged = {}
        )
    }
}
