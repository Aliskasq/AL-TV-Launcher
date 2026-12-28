package com.altvlauncher.data.repository

import com.altvlauncher.data.prefs.SettingsPrefs

class SettingsRepositoryImpl(private val prefs: SettingsPrefs) : SettingsRepository by prefs