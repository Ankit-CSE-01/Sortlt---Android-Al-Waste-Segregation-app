package com.example.project.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.project.data.model.BinIssueType
import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBinLocation
import com.example.project.ui.BinLocatorViewModel
import com.example.project.ui.components.BinChip
import com.example.project.ui.components.EmptyState

@Composable
fun CampusBinLocatorScreen(
    modifier: Modifier = Modifier,
    viewModel: BinLocatorViewModel = hiltViewModel()
) {
    val locations by viewModel.filteredLocations.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedBinFilter.collectAsState()
    val userCoordinates by viewModel.userCoordinates.collectAsState()
    val isGpsLoading by viewModel.isGpsLoading.collectAsState()
    val hasLocationPermission by viewModel.hasLocationPermission.collectAsState()
    val binReportsCount by viewModel.binReportsCount.collectAsState()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.refreshLiveLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            viewModel.refreshLiveLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    CampusBinLocatorContent(
        locations = locations,
        searchQuery = searchQuery,
        selectedFilter = selectedFilter,
        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
        onSelectFilter = { viewModel.onSelectBinFilter(it) },
        userCoordinates = userCoordinates,
        isGpsLoading = isGpsLoading,
        hasLocationPermission = hasLocationPermission,
        binReportsCount = binReportsCount,
        onSubmitBinReport = viewModel::submitBinIssueReport,
        onRequestOrRefreshGps = {
            if (hasLocationPermission) {
                viewModel.refreshLiveLocation()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        modifier = modifier
    )
}

@Composable
fun CampusBinLocatorContent(
    locations: List<CampusBinLocation>,
    searchQuery: String,
    selectedFilter: BinType?,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (BinType?) -> Unit,
    userCoordinates: Pair<Double, Double>? = null,
    isGpsLoading: Boolean = false,
    hasLocationPermission: Boolean = false,
    binReportsCount: Int = 0,
    onSubmitBinReport: (locationId: String, locationName: String, issueType: BinIssueType, notes: String) -> Unit = { _, _, _, _ -> },
    onRequestOrRefreshGps: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var reportTarget by remember { mutableStateOf<CampusBinLocation?>(null) }
    var suggestingNewSpot by remember { mutableStateOf(false) }

    if (reportTarget != null || suggestingNewSpot) {
        BinIssueReportDialog(
            targetLocation = reportTarget,
            userCoordinates = userCoordinates,
            onDismiss = {
                reportTarget = null
                suggestingNewSpot = false
            },
            onSubmit = { issueType, notes ->
                val locId = reportTarget?.id ?: "new_spot"
                val locName = reportTarget?.name ?: "Suggested LPU Bin Spot"
                onSubmitBinReport(locId, locName, issueType, notes)
                Toast.makeText(
                    context,
                    "Report saved! Thanks for keeping LPU bins updated.",
                    Toast.LENGTH_SHORT
                ).show()
                reportTarget = null
                suggestingNewSpot = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Screen Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9))
            ) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Campus Bin Locator",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFF9800).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "LPU",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE65100),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Lovely Professional University • SWM 2016" +
                        if (binReportsCount > 0) " • $binReportsCount report${if (binReportsCount == 1) "" else "s"}" else "",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { suggestingNewSpot = true }) {
                Icon(
                    imageVector = Icons.Default.AddLocationAlt,
                    contentDescription = "Suggest Missing Bin",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search by building, lab, or waste item...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Bin Type Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text("All Points", fontWeight = FontWeight.SemiBold) }
                )
            }
            items(BinType.entries.toTypedArray()) { binType ->
                FilterChip(
                    selected = selectedFilter == binType,
                    onClick = { onSelectFilter(binType) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(binType.color)
                        )
                    },
                    label = { Text(binType.binName.split("/").first().trim(), fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live GPS Nearest-to-Me Status Bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (userCoordinates != null) {
                Color(0xFFE8F5E9)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = if (userCoordinates != null) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isGpsLoading -> "Acquiring live GPS fix..."
                            userCoordinates != null -> String.format(
                                Locale.US,
                                "Nearest to Me • GPS %.4f, %.4f",
                                userCoordinates.first,
                                userCoordinates.second
                            )
                            hasLocationPermission -> "GPS ready • Tap Refresh for nearest sort"
                            else -> "Enable GPS to sort bins nearest to you"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (userCoordinates != null) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isGpsLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    TextButton(onClick = onRequestOrRefreshGps) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasLocationPermission) "Refresh" else "Enable GPS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Visual Campus Map Overview Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LPU Campus Radar Zone",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${locations.size} Drop Points Active",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Canvas stylized campus map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE8F0E8))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Drawing campus pathways
                        val roadColor = Color.White.copy(alpha = 0.7f)
                        drawLine(
                            color = roadColor,
                            start = Offset(0f, size.height * 0.5f),
                            end = Offset(size.width, size.height * 0.5f),
                            strokeWidth = 14f
                        )
                        drawLine(
                            color = roadColor,
                            start = Offset(size.width * 0.4f, 0f),
                            end = Offset(size.width * 0.4f, size.height),
                            strokeWidth = 12f
                        )
                        drawLine(
                            color = roadColor,
                            start = Offset(size.width * 0.75f, 0f),
                            end = Offset(size.width * 0.75f, size.height),
                            strokeWidth = 10f
                        )

                        // Draw hotspot pins corresponding to filtered bins
                        val step = size.width / (locations.size.coerceAtLeast(1) + 1)
                        locations.take(6).forEachIndexed { index, loc ->
                            val cx = step * (index + 1)
                            val cy = (size.height * 0.35f + (index % 3) * 16f).coerceIn(12f, size.height - 12f)
                            drawCircle(
                                color = loc.binType.color.copy(alpha = 0.3f),
                                radius = 10f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = loc.binType.color,
                                radius = 6f,
                                center = Offset(cx, cy)
                            )
                        }
                    }

                    Text(
                        text = "LPU GT Road Campus (Phagwara)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2E7D32).copy(alpha = 0.8f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Location List
        if (locations.isEmpty()) {
            EmptyState(
                title = "No Campus Points Found",
                description = "Try adjusting your search query or selecting 'All Points'.",
                icon = Icons.Default.LocationOn,
                actionLabel = "Clear Filter",
                onActionClick = {
                    onSearchQueryChange("")
                    onSelectFilter(null)
                }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(locations, key = { it.id }) { loc ->
                    LocationCard(
                        location = loc,
                        onReportClick = { reportTarget = loc },
                        onGetDirections = {
                            try {
                                val uri = Uri.parse("geo:${loc.latitude},${loc.longitude}?q=${Uri.encode(loc.name)}")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Location: ${loc.buildingName} (${loc.floorOrSpot})",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LocationCard(
    location: CampusBinLocation,
    onGetDirections: () -> Unit,
    onReportClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = location.binType.color.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Spot Name + Bin Type Badge
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = location.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${location.buildingName} • ${location.floorOrSpot}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                BinChip(binType = location.binType)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Special kiosk badge if applicable
            if (location.isSpecialKiosk) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(location.binType.color.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = location.binType.color,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Designated Campus Drop Box",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = location.binType.color
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Accepted items summary
            Text(
                text = "Drop off: ${location.acceptedItemsSummary}",
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Distance, Hours, Directions CTA
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = "Walking Time",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "~${location.walkingTimeMinutes} mins (${location.distanceMeters}m)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Hours",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = location.operatingHours,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onReportClick,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "Report Issue",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Report", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Get Directions Button
                    Button(
                        onClick = onGetDirections,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Navigate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BinIssueReportDialog(
    targetLocation: CampusBinLocation?,
    userCoordinates: Pair<Double, Double>?,
    onDismiss: () -> Unit,
    onSubmit: (BinIssueType, String) -> Unit
) {
    val availableTypes = if (targetLocation == null) {
        listOf(BinIssueType.NEW_SPOT)
    } else {
        listOf(BinIssueType.BIN_FULL, BinIssueType.BIN_DAMAGED, BinIssueType.WRONG_SIGNAGE)
    }
    var selectedType by remember(targetLocation) { mutableStateOf(availableTypes.first()) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (targetLocation != null) "Report Bin Issue" else "Suggest Missing LPU Bin",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = targetLocation?.name ?: "Drop-off spot near your current location",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (userCoordinates != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format(
                            Locale.US,
                            "GPS attached: %.4f, %.4f",
                            userCoordinates.first,
                            userCoordinates.second
                        ),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableTypes.forEach { issueType ->
                        FilterChip(
                            selected = selectedType == issueType,
                            onClick = { selectedType = issueType },
                            label = { Text(issueType.label, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Details (block, floor, landmark)") },
                    placeholder = { Text("e.g., BH-4 Ground floor bin is overflowing") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(selectedType, notes) }) {
                Text("Submit Report")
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
fun CampusBinLocatorPreview() {
    Surface {
        CampusBinLocatorContent(
            locations = listOf(
                CampusBinLocation(
                    id = "loc_1",
                    name = "Central Library E-Waste Drop Box",
                    buildingName = "Central Library",
                    floorOrSpot = "Ground Floor Entrance",
                    binType = BinType.E_WASTE,
                    acceptedItemsSummary = "Cables, batteries, chargers",
                    distanceMeters = 110,
                    walkingTimeMinutes = 2,
                    operatingHours = "Open 24/7",
                    latitude = 28.5449,
                    longitude = 77.1926,
                    isSpecialKiosk = true
                )
            ),
            searchQuery = "",
            selectedFilter = null,
            onSearchQueryChange = {},
            onSelectFilter = {}
        )
    }
}
