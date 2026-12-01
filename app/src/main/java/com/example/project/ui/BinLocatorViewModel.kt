package com.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.model.BinIssueReport
import com.example.project.data.model.BinIssueType
import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBinLocation
import com.example.project.data.repository.CampusBinRepository
import com.example.project.data.repository.FirebaseTelemetryRepository
import com.example.project.data.repository.UserPreferencesRepository
import com.example.project.location.CampusLocationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BinLocatorViewModel @Inject constructor(
    private val campusBinRepository: CampusBinRepository,
    private val campusLocationProvider: CampusLocationProvider,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val firebaseTelemetryRepository: FirebaseTelemetryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedBinFilter = MutableStateFlow<BinType?>(null)
    val selectedBinFilter: StateFlow<BinType?> = _selectedBinFilter.asStateFlow()

    private val _userCoordinates = MutableStateFlow<Pair<Double, Double>?>(null)
    val userCoordinates: StateFlow<Pair<Double, Double>?> = _userCoordinates.asStateFlow()

    private val _isGpsLoading = MutableStateFlow(false)
    val isGpsLoading: StateFlow<Boolean> = _isGpsLoading.asStateFlow()

    private val _hasLocationPermission = MutableStateFlow(campusLocationProvider.hasLocationPermission())
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    val binReportsCount: StateFlow<Int> = userPreferencesRepository.binIssueReports
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val filteredLocations: StateFlow<List<CampusBinLocation>> = combine(
        campusBinRepository.getAllLocations(),
        _searchQuery,
        _selectedBinFilter,
        _userCoordinates
    ) { locations, query, binFilter, coords ->
        val updatedWithGps = if (coords != null) {
            val (userLat, userLon) = coords
            locations.map { loc ->
                val meters = CampusLocationProvider.calculateHaversineMeters(
                    userLat,
                    userLon,
                    loc.latitude,
                    loc.longitude
                )
                loc.copy(
                    distanceMeters = meters,
                    walkingTimeMinutes = CampusLocationProvider.estimateWalkingMinutes(meters)
                )
            }
        } else {
            locations
        }

        updatedWithGps
            .filter { location ->
                val matchesQuery = query.isBlank() ||
                    location.name.contains(query, ignoreCase = true) ||
                    location.buildingName.contains(query, ignoreCase = true) ||
                    location.floorOrSpot.contains(query, ignoreCase = true) ||
                    location.acceptedItemsSummary.contains(query, ignoreCase = true)

                val matchesBin = binFilter == null || location.binType == binFilter

                matchesQuery && matchesBin
            }
            .sortedBy { it.distanceMeters }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSelectBinFilter(binType: BinType?) {
        _selectedBinFilter.value = if (_selectedBinFilter.value == binType) null else binType
    }

    fun refreshLiveLocation() {
        val permitted = campusLocationProvider.hasLocationPermission()
        _hasLocationPermission.value = permitted
        if (!permitted) return

        viewModelScope.launch {
            _isGpsLoading.value = true
            try {
                val coords = campusLocationProvider.getCurrentCoordinates()
                if (coords != null) {
                    _userCoordinates.value = coords
                }
            } finally {
                _isGpsLoading.value = false
            }
        }
    }

    fun submitBinIssueReport(
        locationId: String,
        locationName: String,
        issueType: BinIssueType,
        notes: String
    ) {
        val coords = _userCoordinates.value
        viewModelScope.launch {
            val report = BinIssueReport(
                id = System.currentTimeMillis(),
                locationId = locationId,
                locationName = locationName,
                issueType = issueType,
                notes = notes.trim(),
                latitude = coords?.first,
                longitude = coords?.second,
                timestamp = System.currentTimeMillis()
            )
            userPreferencesRepository.addBinIssueReport(report)
            firebaseTelemetryRepository.uploadBinIssueReport(report)
        }
    }
}
