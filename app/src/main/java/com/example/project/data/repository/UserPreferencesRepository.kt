package com.example.project.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.project.data.model.AppFeedbackCategory
import com.example.project.data.model.AppFeedbackEntry
import com.example.project.data.model.BinIssueReport
import com.example.project.data.model.BinIssueType
import com.example.project.data.model.BinType
import com.example.project.data.model.LpuStudentProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    private val FORCE_OFFLINE_MODE = booleanPreferencesKey("force_offline_mode")
    private val ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
    private val CURRENT_STREAK = intPreferencesKey("current_streak")
    private val LAST_SCAN_DAY = longPreferencesKey("last_scan_day")
    private val SELECTED_CAMPUS_BLOCK_ID = stringPreferencesKey("selected_campus_block_id")
    private val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
    private val STREAK_REMINDER_ENABLED = booleanPreferencesKey("streak_reminder_enabled")
    private val STUDENT_SIGNED_IN = booleanPreferencesKey("student_signed_in")
    private val STUDENT_NAME = stringPreferencesKey("student_name")
    private val STUDENT_REG_ID = stringPreferencesKey("student_reg_id")
    private val STUDENT_EMAIL = stringPreferencesKey("student_email")
    private val STUDENT_HOSTEL_ZONE = stringPreferencesKey("student_hostel_zone")
    private val AI_HELPFUL_COUNT = intPreferencesKey("ai_helpful_count")
    private val AI_CORRECTED_COUNT = intPreferencesKey("ai_corrected_count")
    private val BIN_REPORTS_JSON = stringPreferencesKey("bin_reports_json")
    private val APP_FEEDBACK_JSON = stringPreferencesKey("app_feedback_json")
    private val MILESTONE_FEEDBACK_DISMISSED = booleanPreferencesKey("milestone_feedback_dismissed")

    companion object {
        const val DEFAULT_CAMPUS_BLOCK_ID = "bh_4"
        private const val BLOCK_POINTS_PREFIX = "block_points_"
        private const val BLOCK_SCANS_PREFIX = "block_scans_"
        private const val SYNCED_STREAK_PREFIX = "synced_streak_"
        private const val LEARNED_BIN_PREFIX = "learned_bin_"
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED] ?: false
    }

    val forceOfflineMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[FORCE_OFFLINE_MODE] ?: false
    }

    val analyticsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ANALYTICS_ENABLED] ?: false
    }

    val darkModeOverride: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[DARK_MODE_ENABLED]
    }

    val streakReminderEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[STREAK_REMINDER_ENABLED] ?: true
    }

    val studentProfile: Flow<LpuStudentProfile> = context.dataStore.data.map { prefs ->
        LpuStudentProfile(
            isSignedIn = prefs[STUDENT_SIGNED_IN] ?: false,
            name = prefs[STUDENT_NAME] ?: "",
            regId = prefs[STUDENT_REG_ID] ?: "",
            email = prefs[STUDENT_EMAIL] ?: "",
            hostelOrZone = prefs[STUDENT_HOSTEL_ZONE] ?: LpuStudentProfile.DEFAULT_ZONE
        )
    }

    val aiHelpfulCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[AI_HELPFUL_COUNT] ?: 0
    }

    val aiCorrectedCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[AI_CORRECTED_COUNT] ?: 0
    }

    val milestoneFeedbackDismissed: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[MILESTONE_FEEDBACK_DISMISSED] ?: false
    }

    val binIssueReports: Flow<List<BinIssueReport>> = context.dataStore.data.map { prefs ->
        parseBinReports(prefs[BIN_REPORTS_JSON])
    }

    val appFeedbackEntries: Flow<List<AppFeedbackEntry>> = context.dataStore.data.map { prefs ->
        parseAppFeedback(prefs[APP_FEEDBACK_JSON])
    }

    val selectedCampusBlockId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_CAMPUS_BLOCK_ID] ?: DEFAULT_CAMPUS_BLOCK_ID
    }

    val userBlockPointsMap: Flow<Map<String, Int>> = context.dataStore.data.map { prefs ->
        prefs.asMap().entries.mapNotNull { (key, value) ->
            if (key.name.startsWith(BLOCK_POINTS_PREFIX) && value is Int) {
                key.name.removePrefix(BLOCK_POINTS_PREFIX) to value
            } else {
                null
            }
        }.toMap()
    }

    val userBlockScansMap: Flow<Map<String, Int>> = context.dataStore.data.map { prefs ->
        prefs.asMap().entries.mapNotNull { (key, value) ->
            if (key.name.startsWith(BLOCK_SCANS_PREFIX) && value is Int) {
                key.name.removePrefix(BLOCK_SCANS_PREFIX) to value
            } else {
                null
            }
        }.toMap()
    }

    val currentStreak: Flow<Int> = context.dataStore.data.map { prefs ->
        val streak = prefs[CURRENT_STREAK] ?: 0
        val lastDay = prefs[LAST_SCAN_DAY] ?: 0L
        val today = System.currentTimeMillis() / (1000L * 60 * 60 * 24)

        // If user missed more than 1 full day, streak resets to 0 until next scan
        if (lastDay != 0L && (today - lastDay) > 1L) {
            0
        } else {
            maxOf(streak, 1) // Default to 1 if active today
        }
    }

    suspend fun recordScanEvent() {
        val today = System.currentTimeMillis() / (1000L * 60 * 60 * 24)
        context.dataStore.edit { prefs ->
            val lastDay = prefs[LAST_SCAN_DAY] ?: 0L
            val currentStreakVal = prefs[CURRENT_STREAK] ?: 0

            when {
                lastDay == today -> {
                    // Already scanned today, keep current streak
                }
                lastDay == today - 1L -> {
                    // Consecutive day scan!
                    prefs[CURRENT_STREAK] = currentStreakVal + 1
                    prefs[LAST_SCAN_DAY] = today
                }
                else -> {
                    // First scan or streak broken
                    prefs[CURRENT_STREAK] = 1
                    prefs[LAST_SCAN_DAY] = today
                }
            }

            val regId = prefs[STUDENT_REG_ID].orEmpty()
            if ((prefs[STUDENT_SIGNED_IN] == true) && regId.isNotBlank()) {
                val syncedKey = intPreferencesKey("$SYNCED_STREAK_PREFIX$regId")
                prefs[syncedKey] = prefs[CURRENT_STREAK] ?: 1
            }
        }
    }

    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setForceOfflineMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[FORCE_OFFLINE_MODE] = enabled
        }
    }

    suspend fun setAnalyticsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ANALYTICS_ENABLED] = enabled
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setStreakReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[STREAK_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setSelectedCampusBlock(blockId: String) {
        context.dataStore.edit { prefs ->
            prefs[SELECTED_CAMPUS_BLOCK_ID] = blockId
        }
    }

    suspend fun awardEcoPointsToSelectedBlock(points: Int, incrementScanCount: Boolean = false) {
        if (points <= 0 && !incrementScanCount) return
        context.dataStore.edit { prefs ->
            val blockId = prefs[SELECTED_CAMPUS_BLOCK_ID] ?: DEFAULT_CAMPUS_BLOCK_ID
            val pointsKey = intPreferencesKey("$BLOCK_POINTS_PREFIX$blockId")
            prefs[pointsKey] = (prefs[pointsKey] ?: 0) + points
            if (incrementScanCount) {
                val scansKey = intPreferencesKey("$BLOCK_SCANS_PREFIX$blockId")
                prefs[scansKey] = (prefs[scansKey] ?: 0) + 1
            }
        }
    }

    suspend fun signInLpuStudent(
        name: String,
        regId: String,
        email: String,
        hostelOrZone: String
    ) {
        val cleanName = name.trim()
        val cleanRegId = regId.trim()
        val cleanEmail = email.trim()
        context.dataStore.edit { prefs ->
            prefs[STUDENT_SIGNED_IN] = true
            prefs[STUDENT_NAME] = cleanName
            prefs[STUDENT_REG_ID] = cleanRegId
            prefs[STUDENT_EMAIL] = cleanEmail
            prefs[STUDENT_HOSTEL_ZONE] = hostelOrZone
            prefs[ONBOARDING_COMPLETED] = true

            LpuStudentProfile.toLeaderboardBlockId(hostelOrZone)?.let { blockId ->
                prefs[SELECTED_CAMPUS_BLOCK_ID] = blockId
            }

            // Sync Eco-Impact streak for this LPU Registration ID
            val syncedKey = intPreferencesKey("$SYNCED_STREAK_PREFIX$cleanRegId")
            val syncedStreak = prefs[syncedKey] ?: 0
            val localStreak = prefs[CURRENT_STREAK] ?: 0
            val mergedStreak = maxOf(syncedStreak, localStreak, 1)
            prefs[CURRENT_STREAK] = mergedStreak
            prefs[syncedKey] = mergedStreak
        }
    }

    suspend fun signOutToGuest() {
        context.dataStore.edit { prefs ->
            val regId = prefs[STUDENT_REG_ID].orEmpty()
            if (regId.isNotBlank()) {
                val syncedKey = intPreferencesKey("$SYNCED_STREAK_PREFIX$regId")
                prefs[syncedKey] = maxOf(prefs[CURRENT_STREAK] ?: 1, prefs[syncedKey] ?: 0)
            }
            prefs[STUDENT_SIGNED_IN] = false
        }
    }

    suspend fun recordAiHelpful() {
        context.dataStore.edit { prefs ->
            prefs[AI_HELPFUL_COUNT] = (prefs[AI_HELPFUL_COUNT] ?: 0) + 1
        }
    }

    suspend fun recordAiCorrected(itemName: String, correctedBin: BinType) {
        val normalized = normalizeItemKey(itemName)
        context.dataStore.edit { prefs ->
            prefs[AI_CORRECTED_COUNT] = (prefs[AI_CORRECTED_COUNT] ?: 0) + 1
            if (normalized.isNotEmpty()) {
                val key = stringPreferencesKey("$LEARNED_BIN_PREFIX$normalized")
                prefs[key] = correctedBin.name
            }
        }
    }

    suspend fun getLearnedBinForItem(itemName: String): BinType? {
        val normalized = normalizeItemKey(itemName)
        if (normalized.isEmpty()) return null
        val prefs = context.dataStore.data.first()
        val key = stringPreferencesKey("$LEARNED_BIN_PREFIX$normalized")
        val raw = prefs[key] ?: return null
        return BinType.entries.find { it.name == raw }
    }

    suspend fun addBinIssueReport(report: BinIssueReport) {
        context.dataStore.edit { prefs ->
            val current = parseBinReports(prefs[BIN_REPORTS_JSON]).toMutableList()
            current.add(0, report)
            val arr = JSONArray()
            current.take(50).forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("locationId", item.locationId)
                        put("locationName", item.locationName)
                        put("issueType", item.issueType.name)
                        put("notes", item.notes)
                        if (item.latitude != null) put("latitude", item.latitude)
                        if (item.longitude != null) put("longitude", item.longitude)
                        put("timestamp", item.timestamp)
                    }
                )
            }
            prefs[BIN_REPORTS_JSON] = arr.toString()
        }
    }

    suspend fun addAppFeedback(entry: AppFeedbackEntry) {
        context.dataStore.edit { prefs ->
            val current = parseAppFeedback(prefs[APP_FEEDBACK_JSON]).toMutableList()
            current.add(0, entry)
            val arr = JSONArray()
            current.take(50).forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("rating", item.rating)
                        put("category", item.category.name)
                        put("message", item.message)
                        put("timestamp", item.timestamp)
                    }
                )
            }
            prefs[APP_FEEDBACK_JSON] = arr.toString()
            prefs[MILESTONE_FEEDBACK_DISMISSED] = true
        }
    }

    suspend fun dismissMilestoneFeedback() {
        context.dataStore.edit { prefs ->
            prefs[MILESTONE_FEEDBACK_DISMISSED] = true
        }
    }

    private fun normalizeItemKey(itemName: String): String {
        return itemName.lowercase().trim().replace(Regex("[^a-z0-9]+"), "_")
    }

    private fun parseBinReports(json: String?): List<BinIssueReport> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val type = BinIssueType.entries.find { it.name == obj.optString("issueType") }
                        ?: BinIssueType.BIN_FULL
                    val lat = if (obj.has("latitude")) obj.optDouble("latitude") else null
                    val lon = if (obj.has("longitude")) obj.optDouble("longitude") else null
                    add(
                        BinIssueReport(
                            id = obj.optLong("id"),
                            locationId = obj.optString("locationId"),
                            locationName = obj.optString("locationName"),
                            issueType = type,
                            notes = obj.optString("notes"),
                            latitude = lat,
                            longitude = lon,
                            timestamp = obj.optLong("timestamp")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseAppFeedback(json: String?): List<AppFeedbackEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val category = AppFeedbackCategory.entries.find { it.name == obj.optString("category") }
                        ?: AppFeedbackCategory.SUGGESTION
                    add(
                        AppFeedbackEntry(
                            id = obj.optLong("id"),
                            rating = obj.optInt("rating", 5),
                            category = category,
                            message = obj.optString("message"),
                            timestamp = obj.optLong("timestamp")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
