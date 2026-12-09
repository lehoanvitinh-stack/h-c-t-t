package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnectionType(val label: String) {
    WIFI("Wi-Fi"),
    ETHERNET("Mạng dây (LAN)"),
    CELLULAR("Di động (4G/5G)"),
    OTHER("Kết nối mạng"),
    OFFLINE("Ngoại tuyến"),
}

data class NetworkStatus(
    val isConnected: Boolean = false,
    val connectionType: ConnectionType = ConnectionType.OFFLINE,
)

class NetworkConnectivityObserver(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _status = MutableStateFlow(readCurrentStatus())
    val status: StateFlow<NetworkStatus> = _status.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = readCurrentStatus()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
        ) {
            val status = statusFromCapabilities(networkCapabilities)
            _status.value = if (status.isConnected) status else readCurrentStatus()
        }

        override fun onLost(network: Network) {
            _status.value = readCurrentStatus()
        }

        override fun onUnavailable() {
            _status.value = readCurrentStatus()
        }
    }

    init {
        val registeredDefault = runCatching {
            connectivityManager?.registerDefaultNetworkCallback(callback)
            true
        }.getOrDefault(false)

        if (!registeredDefault) {
            runCatching {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                connectivityManager?.registerNetworkCallback(request, callback)
            }
        }
    }

    fun refreshNow(): NetworkStatus {
        val latest = readCurrentStatus()
        _status.value = latest
        return latest
    }

    fun unregister() {
        runCatching {
            connectivityManager?.unregisterNetworkCallback(callback)
        }
    }

    @Suppress("DEPRECATION")
    private fun readCurrentStatus(): NetworkStatus {
        val cm = connectivityManager
            ?: return NetworkStatus(isConnected = true, connectionType = ConnectionType.OTHER)

        val activeNetwork = cm.activeNetwork
        if (activeNetwork != null) {
            val caps = cm.getNetworkCapabilities(activeNetwork)
            if (caps != null) {
                val status = statusFromCapabilities(caps)
                if (status.isConnected) return status
            }
        }

        // Check all networks (handles Android TV Box LAN/VPN/bridge cases where activeNetwork lags)
        runCatching { cm.allNetworks }.getOrNull()?.forEach { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@forEach
            val status = statusFromCapabilities(caps)
            if (status.isConnected) return status
        }

        // Fallback for older Android TV Box firmware / custom ROMs
        val activeInfo = runCatching { cm.activeNetworkInfo }.getOrNull()
        if (activeInfo != null && activeInfo.isConnected) {
            val type = when (activeInfo.type) {
                ConnectivityManager.TYPE_ETHERNET -> ConnectionType.ETHERNET
                ConnectivityManager.TYPE_WIFI -> ConnectionType.WIFI
                ConnectivityManager.TYPE_MOBILE -> ConnectionType.CELLULAR
                else -> ConnectionType.OTHER
            }
            return NetworkStatus(isConnected = true, connectionType = type)
        }

        return NetworkStatus(isConnected = false, connectionType = ConnectionType.OFFLINE)
    }

    private fun statusFromCapabilities(caps: NetworkCapabilities): NetworkStatus {
        val hasInternetCapability = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val hasKnownTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

        val hasInternet = (hasInternetCapability && (isValidated || hasKnownTransport)) ||
            (isValidated && hasKnownTransport)
        if (!hasInternet) {
            return NetworkStatus(isConnected = false, connectionType = ConnectionType.OFFLINE)
        }
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.CELLULAR
            else -> ConnectionType.OTHER
        }
        return NetworkStatus(isConnected = true, connectionType = type)
    }
}
