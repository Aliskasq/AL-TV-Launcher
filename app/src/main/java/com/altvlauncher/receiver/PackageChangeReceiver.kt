package com.altvlauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.altvlauncher.data.repository.AppRepositoryImpl

private const val TAG = "PackageChangeReceiver"

/**
 * Receives PACKAGE_ADDED / PACKAGE_REMOVED / PACKAGE_CHANGED to refresh the app list.
 * Never blocks the system and never crashes on database errors.
 */
class PackageChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        when (action) {
            android.content.Intent.ACTION_PACKAGE_ADDED,
            android.content.Intent.ACTION_PACKAGE_REMOVED,
            android.content.Intent.ACTION_PACKAGE_CHANGED -> {
                try {
                    val appRepository = AppRepositoryImpl(context)
                    appRepository.refreshApps()
                } catch (e: Exception) {
                    Log.e(TAG, "PackageChangeReceiver failed, ignoring", e)
                }
            }
        }
    }
}