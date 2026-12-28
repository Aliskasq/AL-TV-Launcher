package com.altvlauncher.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.altvlauncher.manager.MediaReceiverManager

/**
 * Foreground service hosting the local media receiver (HTTP + DLNA/UPnP DMR).
 * Runs while media transfer or playback is active.
 */
class MediaReceiverService : Service() {

    private lateinit var mediaReceiverManager: MediaReceiverManager

    override fun onCreate() {
        super.onCreate()
        mediaReceiverManager = MediaReceiverManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        mediaReceiverManager.isRunning = true
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onDestroy() {
        mediaReceiverManager.isRunning = false
        super.onDestroy()
    }
}