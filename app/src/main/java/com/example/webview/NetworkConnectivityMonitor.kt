package com.example.webview

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper

class NetworkConnectivityMonitor(
  context: Context,
  private val onConnectivityChanged: (Boolean) -> Unit,
) {

  private val connectivityManager =
    context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
  private val mainHandler = Handler(Looper.getMainLooper())
  private var lastKnownOnline: Boolean = isCurrentlyOnline()
  private var isRegistered = false

  private val networkCallback =
    object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        notifyIfChanged(true)
      }

      override fun onLost(network: Network) {
        notifyIfChanged(isCurrentlyOnline())
      }

      override fun onCapabilitiesChanged(
        network: Network,
        networkCapabilities: NetworkCapabilities,
      ) {
        val hasInternet =
          networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        notifyIfChanged(hasInternet)
      }
    }

  fun isCurrentlyOnline(): Boolean {
    val activeNetwork = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  fun register() {
    if (isRegistered) return
    isRegistered = true
    lastKnownOnline = isCurrentlyOnline()
    runCatching { connectivityManager.registerDefaultNetworkCallback(networkCallback) }
  }

  fun unregister() {
    if (!isRegistered) return
    isRegistered = false
    runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
  }

  private fun notifyIfChanged(online: Boolean) {
    mainHandler.post {
      if (online != lastKnownOnline) {
        lastKnownOnline = online
        onConnectivityChanged(online)
      }
    }
  }
}
