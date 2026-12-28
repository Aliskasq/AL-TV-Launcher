package com.altvlauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.altvlauncher.data.repository.AppRepositoryImpl

private const val TAG = "BootReceiver"

/**
 * Receives BOOT_COMPLETED and refreshes the app cache.
 * Never blocks boot and never crashes the device if the database is unavailable.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != android.content.Intent.ACTION_BOOT_COMPLETED) {
            return
        }
        try {
            // Pre-warm app cache in the background; does not auto-launch the launcher
            // and does not change the default launcher.
            val appRepository = AppRepositoryImpl(context)
            appRepository.refreshApps()
        } catch (e: Exception) {
            Log.e(TAG, "BootReceiver failed, ignoring to avoid boot loop", e)
            // Intentionally swallow: the device must always boot to the stock interface.
        }
    }
}