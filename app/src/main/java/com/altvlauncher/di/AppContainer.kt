package com.altvlauncher.di

import android.content.Context
import com.altvlauncher.manager.AppManager
import com.altvlauncher.manager.BrightnessManager
import com.altvlauncher.manager.DeviceCompatManager
import com.altvlauncher.manager.MediaReceiverManager
import com.altvlauncher.manager.RemoteManager
import com.altvlauncher.manager.WallpaperManager
import com.altvlauncher.data.repository.AppRepositoryImpl
import com.altvlauncher.data.repository.SettingsRepositoryImpl
import com.altvlauncher.domain.repository.AppRepository
import com.altvlauncher.domain.repository.SettingsRepository

/**
 * Manual dependency injection container.
 * Keeps singletons for managers and repositories without a heavy DI framework,
 * which is important for low-RAM TV boxes (2 GB).
 */
class AppContainer(private val context: Context) {

    val appRepository: AppRepository = AppRepositoryImpl(context)
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(context)

    val appManager: AppManager = AppManager(context, appRepository)
    val brightnessManager: BrightnessManager = BrightnessManager(context, settingsRepository)
    val wallpaperManager: WallpaperManager = WallpaperManager(context, settingsRepository)
    val remoteManager: RemoteManager = RemoteManager(context, appRepository)
    val mediaReceiverManager: MediaReceiverManager = MediaReceiverManager(context)
    val deviceCompatManager: DeviceCompatManager = DeviceCompatManager(context)
}