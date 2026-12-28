package com.altvlauncher.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.altvlauncher.domain.model.AppInfo
import com.altvlauncher.domain.model.AppCategory
import com.altvlauncher.domain.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel(private val appRepository: AppRepository) : ViewModel() {

    private val _apps = MutableLiveData<List<AppInfo>>(emptyList())
    val apps: LiveData<List<AppInfo>> = _apps

    private val _categories = MutableLiveData<List<AppCategory>>(emptyList())
    val categories: LiveData<List<AppCategory>> = _categories

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    init {
        refresh()
    }

    fun refresh() {
        _loading.value = true
        CoroutineScope(Dispatchers.IO).launch {
            appRepository.refreshApps()
            val apps = appRepository.getApps().first()
            val categories = appRepository.getCategories().first()
            CoroutineScope(Dispatchers.Main.immediate).launch {
                _apps.value = apps
                _categories.value = categories
                _loading.value = false
            }
        }
    }

    fun launchApp(packageName: String): Boolean {
        return appRepository.launchApp(packageName)
    }

    fun toggleFavorite(packageName: String) {
        appRepository.toggleFavorite(packageName)
    }

    fun hideApp(packageName: String) {
        appRepository.hideApp(packageName)
        val current = _apps.value ?: emptyList()
        _apps.value = current.filter { it.packageName != packageName }
    }
}