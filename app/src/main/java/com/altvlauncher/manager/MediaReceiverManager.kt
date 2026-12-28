package com.altvlauncher.manager

import android.content.Context
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Collections

/**
 * Manages the local media receiver: HTTP server + DLNA/UPnP DMR.
 * Receives photos, videos, and audio from phones on the same Wi-Fi network.
 */
class MediaReceiverManager(private val context: Context) {

    var isRunning: Boolean = false

    fun getLocalIpAddress(): String? {
        val wm = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val connectionInfo = wm.connectionInfo
        if (connectionInfo == null) return null
        val ipInt = connectionInfo.ipAddress
        return if (ipInt != 0) {
            String.format(
                "%d.%d.%d.%d",
                ipInt and 0xFF,
                (ipInt shr 8) and 0xFF,
                (ipInt shr 16) and 0xFF,
                (ipInt shr 24) and 0xFF
            )
        } else null
    }

    /** Alternative: enumerate network interfaces for IPv4. */
    fun getLocalIpAddressViaInterfaces(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            if (interfaces != null) {
                interfaces.asSequence().whileHasNext().map { it.next() }
                    .filter { it.isUp && !it.isLoopback }
                    .flatMap { it.inetAddresses.asSequence() }
                    .map { it.next() }
                    .filter { !it.isLoopbackAddress && it.hostAddress.contains(".") }
                    .map { it.hostAddress }
                    .returnFirstOrNull { true }
            }
        } catch (e: Exception) {
            return null
        }
        return null
    }
}