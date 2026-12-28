package com.altvlauncher.ui.home

import androidx.leanback.widget.ArrayObjectAdapter
import com.altvlauncher.domain.model.AppInfo

/**
 * Adapter for a single horizontal row of app cards.
 * Reuses HomeFragment.AppCardPresenter for rendering.
 */
class SectionAdapter : ArrayObjectAdapter(HomeFragment.AppCardPresenter()) {
    fun addApp(app: AppInfo) {
        add(app)
    }
    fun setApps(apps: List<AppInfo>) {
        clear()
        apps.forEach { add(it) }
    }
}