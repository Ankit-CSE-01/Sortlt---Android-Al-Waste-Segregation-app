package com.example.project

import android.app.Application
import android.content.pm.ApplicationInfo
import com.example.project.data.repository.FirebaseTelemetryRepository
import com.example.project.data.repository.UserPreferencesRepository
import com.example.project.notifications.EcoStreakNotifier
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SortItApplication : Application() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var firebaseTelemetryRepository: FirebaseTelemetryRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        
        Firebase.initialize(context = this)
        
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            // Use Debug Provider for local testing/emulator
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } else {
            // Use Play Integrity for release builds
            Firebase.appCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }

        EcoStreakNotifier.scheduleDailyReminder(this)

        appScope.launch {
            val analyticsEnabled = userPreferencesRepository.analyticsEnabled.first()
            firebaseTelemetryRepository.syncCollectionPreference(analyticsEnabled)
        }
    }
}
