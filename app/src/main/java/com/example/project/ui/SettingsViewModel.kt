package com.example.project.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.model.AppFeedbackCategory
import com.example.project.data.model.AppFeedbackEntry
import com.example.project.data.model.BinIssueReport
import com.example.project.data.model.LpuStudentProfile
import com.example.project.data.repository.FirebaseTelemetryRepository
import com.example.project.data.repository.UserPreferencesRepository
import com.example.project.notifications.EcoStreakNotifier
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val firebaseTelemetryRepository: FirebaseTelemetryRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    val forceOfflineMode: StateFlow<Boolean> = userPreferencesRepository.forceOfflineMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val analyticsEnabled: StateFlow<Boolean> = userPreferencesRepository.analyticsEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val darkModeOverride: StateFlow<Boolean?> = userPreferencesRepository.darkModeOverride
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val streakReminderEnabled: StateFlow<Boolean> = userPreferencesRepository.streakReminderEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val studentProfile: StateFlow<LpuStudentProfile> = userPreferencesRepository.studentProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LpuStudentProfile()
        )

    val aiHelpfulCount: StateFlow<Int> = userPreferencesRepository.aiHelpfulCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val aiCorrectedCount: StateFlow<Int> = userPreferencesRepository.aiCorrectedCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val appFeedbackEntries: StateFlow<List<AppFeedbackEntry>> = userPreferencesRepository.appFeedbackEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val binIssueReports: StateFlow<List<BinIssueReport>> = userPreferencesRepository.binIssueReports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val appFeedbackCount: StateFlow<Int> = userPreferencesRepository.appFeedbackEntries
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun setForceOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setForceOfflineMode(enabled)
        }
    }

    fun setAnalyticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setAnalyticsEnabled(enabled)
            firebaseTelemetryRepository.syncCollectionPreference(enabled)
        }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDarkModeEnabled(enabled)
        }
    }

    fun setStreakReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setStreakReminderEnabled(enabled)
            if (enabled) {
                EcoStreakNotifier.scheduleDailyReminder(context)
            } else {
                EcoStreakNotifier.cancelDailyReminder(context)
            }
        }
    }

    fun sendTestStreakReminder() {
        EcoStreakNotifier.triggerImmediateReminder(context)
    }

    fun signOutToGuest() {
        viewModelScope.launch {
            userPreferencesRepository.signOutToGuest()
        }
    }

    fun submitAppFeedback(
        rating: Int,
        category: AppFeedbackCategory,
        message: String
    ) {
        viewModelScope.launch {
            val entry = AppFeedbackEntry(
                id = System.currentTimeMillis(),
                rating = rating.coerceIn(1, 5),
                category = category,
                message = message.trim(),
                timestamp = System.currentTimeMillis()
            )
            userPreferencesRepository.addAppFeedback(entry)
            firebaseTelemetryRepository.uploadAppFeedback(entry)
        }
    }
}
