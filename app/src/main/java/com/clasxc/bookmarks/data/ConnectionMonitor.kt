package com.clasxc.bookmarks.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ConnStatus { ONLINE, LIMITED, OFFLINE }

object ConnectionMonitor {
    private val _status = MutableStateFlow(ConnStatus.ONLINE)
    val status: StateFlow<ConnStatus> = _status.asStateFlow()

    private var started = false
    private var hasNetwork = true
    private var lastApiFailed = false

    fun start(context: Context) {
        if (started) return
        started = true

        val cm = context.applicationContext.getSystemService(ConnectivityManager::class.java)
        hasNetwork = cm.activeNetwork?.let { net ->
            cm.getNetworkCapabilities(net)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } == true
        recompute()

        cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                hasNetwork = true
                recompute()
            }

            override fun onLost(network: Network) {
                hasNetwork = false
                recompute()
            }
        })
    }

    // Called by the Open Library code after every request.
    fun reportApi(success: Boolean) {
        lastApiFailed = !success
        recompute()
    }

    private fun recompute() {
        _status.value = when {
            !hasNetwork -> ConnStatus.OFFLINE
            lastApiFailed -> ConnStatus.LIMITED
            else -> ConnStatus.ONLINE
        }
    }
}