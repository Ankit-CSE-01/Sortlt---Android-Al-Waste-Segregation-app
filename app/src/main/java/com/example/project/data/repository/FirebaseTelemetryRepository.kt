package com.example.project.data.repository

import android.os.Build
import android.os.Bundle
import android.util.Log
import com.example.project.BuildConfig
import com.example.project.ai.WasteResult
import com.example.project.data.model.AppFeedbackEntry
import com.example.project.data.model.BinIssueReport
import com.example.project.data.model.BinType
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Syncs feedback, LPU bin reports, AI corrections, and opt-in Analytics/Crashlytics
 * to Firebase project `wastesortingapp-8d0cc` so the developer can monitor everything
 * from the Firebase Console.
 */
@Singleton
class FirebaseTelemetryRepository @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val firestore by lazy { Firebase.firestore }
    private val analytics by lazy { Firebase.analytics }
    private val crashlytics by lazy { Firebase.crashlytics }

    fun syncCollectionPreference(enabled: Boolean) {
        try {
            analytics.setAnalyticsCollectionEnabled(enabled)
            crashlytics.isCrashlyticsCollectionEnabled = enabled
        } catch (e: Exception) {
            Log.w(TAG, "Failed to update Firebase collection preference", e)
        }
    }

    fun logScanAndSyncLeaderboard(
        result: WasteResult,
        ecoPointsAwarded: Int
    ) {
        ioScope.launch {
            try {
                val blockId = userPreferencesRepository.selectedCampusBlockId.first()
                if (ecoPointsAwarded > 0) {
                    val leaderboardUpdate = hashMapOf<String, Any>(
                        "blockId" to blockId,
                        "communityPoints" to FieldValue.increment(ecoPointsAwarded.toLong()),
                        "communityScans" to FieldValue.increment(if (result.notWaste) 0L else 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    firestore.collection(COLLECTION_LEADERBOARD)
                        .document(blockId)
                        .set(leaderboardUpdate, SetOptions.merge())
                }

                if (userPreferencesRepository.analyticsEnabled.first()) {
                    crashlytics.setCustomKey("lpu_block", blockId)
                    crashlytics.setCustomKey("last_bin_type", result.binType.name)

                    val params = Bundle().apply {
                        putString("bin_type", result.binType.name)
                        putBoolean("is_offline", result.isOfflineGuess)
                        putBoolean("has_ric_code", result.ricDetection != null)
                        putString("lpu_block", blockId)
                        putInt("eco_points", ecoPointsAwarded)
                    }
                    analytics.logEvent("waste_scan", params)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Non-fatal scan telemetry sync skipped: ${e.message}")
            }
        }
    }

    fun uploadAppFeedback(entry: AppFeedbackEntry) {
        ioScope.launch {
            try {
                val profile = userPreferencesRepository.studentProfile.first()
                val blockId = userPreferencesRepository.selectedCampusBlockId.first()
                val zone = if (profile.isSignedIn) profile.hostelOrZone else "Guest"

                val payload = hashMapOf(
                    "localId" to entry.id,
                    "rating" to entry.rating,
                    "category" to entry.category.name,
                    "categoryLabel" to entry.category.label,
                    "message" to entry.message,
                    "lpuZone" to zone,
                    "studentRegId" to if (profile.isSignedIn) profile.regId else "",
                    "selectedBlockId" to blockId,
                    "deviceModel" to Build.MODEL,
                    "androidVersion" to Build.VERSION.RELEASE,
                    "appVersion" to BuildConfig.VERSION_NAME,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                firestore.collection(COLLECTION_APP_FEEDBACK).add(payload)

                if (userPreferencesRepository.analyticsEnabled.first()) {
                    val params = Bundle().apply {
                        putInt("rating", entry.rating)
                        putString("category", entry.category.name)
                        putString("lpu_zone", zone)
                    }
                    analytics.logEvent("app_feedback_submitted", params)
                }
            } catch (e: Exception) {
                Log.w(TAG, "App feedback cloud sync queued/skipped: ${e.message}")
            }
        }
    }

    fun uploadBinIssueReport(report: BinIssueReport) {
        ioScope.launch {
            try {
                val profile = userPreferencesRepository.studentProfile.first()
                val zone = if (profile.isSignedIn) profile.hostelOrZone else "Guest"

                val payload = hashMapOf<String, Any?>(
                    "localId" to report.id,
                    "locationId" to report.locationId,
                    "locationName" to report.locationName,
                    "issueType" to report.issueType.name,
                    "issueLabel" to report.issueType.label,
                    "notes" to report.notes,
                    "latitude" to report.latitude,
                    "longitude" to report.longitude,
                    "lpuZone" to zone,
                    "status" to "OPEN",
                    "appVersion" to BuildConfig.VERSION_NAME,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                firestore.collection(COLLECTION_BIN_REPORTS).add(payload)

                if (userPreferencesRepository.analyticsEnabled.first()) {
                    val params = Bundle().apply {
                        putString("location_id", report.locationId)
                        putString("issue_type", report.issueType.name)
                    }
                    analytics.logEvent("bin_issue_reported", params)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Bin report cloud sync queued/skipped: ${e.message}")
            }
        }
    }

    fun uploadAiFeedback(
        itemName: String,
        predictedBin: BinType,
        correctedBin: BinType?,
        isHelpful: Boolean,
        isOfflineGuess: Boolean
    ) {
        ioScope.launch {
            try {
                val profile = userPreferencesRepository.studentProfile.first()
                val zone = if (profile.isSignedIn) profile.hostelOrZone else "Guest"

                val payload = hashMapOf(
                    "itemName" to itemName,
                    "predictedBin" to predictedBin.name,
                    "correctedBin" to (correctedBin?.name ?: ""),
                    "isHelpful" to isHelpful,
                    "isOfflineGuess" to isOfflineGuess,
                    "lpuZone" to zone,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                firestore.collection(COLLECTION_AI_FEEDBACK).add(payload)

                if (userPreferencesRepository.analyticsEnabled.first()) {
                    val params = Bundle().apply {
                        putBoolean("is_helpful", isHelpful)
                        putString("predicted_bin", predictedBin.name)
                        putString("corrected_bin", correctedBin?.name ?: "none")
                    }
                    analytics.logEvent("ai_feedback", params)
                }
            } catch (e: Exception) {
                Log.w(TAG, "AI feedback cloud sync queued/skipped: ${e.message}")
            }
        }
    }

    fun recordNonFatalError(tag: String, throwable: Throwable) {
        ioScope.launch {
            try {
                if (userPreferencesRepository.analyticsEnabled.first()) {
                    crashlytics.setCustomKey("error_tag", tag)
                    crashlytics.recordException(throwable)
                }
            } catch (_: Exception) {
                // Ignore if Crashlytics is unavailable
            }
        }
    }

    companion object {
        private const val TAG = "FirebaseTelemetry"
        const val COLLECTION_APP_FEEDBACK = "app_feedback"
        const val COLLECTION_BIN_REPORTS = "bin_reports"
        const val COLLECTION_AI_FEEDBACK = "ai_feedback"
        const val COLLECTION_LEADERBOARD = "lpu_leaderboard"
    }
}
