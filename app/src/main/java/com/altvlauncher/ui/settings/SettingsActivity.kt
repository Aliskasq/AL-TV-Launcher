package com.altvlauncher.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.altvlauncher.R

/**
 * Settings activity: appearance, brightness, media receiver, backup, profile.
 */
class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
    }
}