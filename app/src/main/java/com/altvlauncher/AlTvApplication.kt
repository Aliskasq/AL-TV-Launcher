package com.altvlauncher

import android.app.Application
import com.altvlauncher.di.AppContainer

/**
 * Application entry point for AL TV Launcher.
 * Initializes the DI container and app-wide managers.
 */
class AlTvApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}