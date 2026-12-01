package com.example.project.network

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * BroadcastReceiver listening for connectivity changes and reporting live online/offline state.
 */
class NetworkConnectivityReceiver(
    private val onConnectivityChanged: (Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        onConnectivityChanged(isNetworkAvailable(context))
    }

    companion object {
        fun isNetworkAvailable(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }
}

@Singleton
class NetworkStatusMonitor @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _isOnline = MutableStateFlow(NetworkConnectivityReceiver.isNetworkAvailable(context))
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    @Suppress("DEPRECATION")
    private val broadcastReceiver = NetworkConnectivityReceiver { online ->
        _isOnline.value = online
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = NetworkConnectivityReceiver.isNetworkAvailable(context)
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val validated =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            _isOnline.value = validated
        }

        override fun onLost(network: Network) {
            _isOnline.value = NetworkConnectivityReceiver.isNetworkAvailable(context)
        }
    }

    init {
        @Suppress("DEPRECATION")
        ContextCompat.registerReceiver(
            context,
            broadcastReceiver,
            IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            connectivityManager?.registerNetworkCallback(request, networkCallback)
        } catch (_: Exception) {
            // BroadcastReceiver continues to provide connectivity updates if callback registration fails
        }
    }

    fun isCurrentlyOnline(): Boolean {
        val online = NetworkConnectivityReceiver.isNetworkAvailable(context)
        _isOnline.value = online
        return online
    }
}
