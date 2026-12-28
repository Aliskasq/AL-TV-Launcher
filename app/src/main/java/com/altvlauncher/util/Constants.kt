package com.altvlauncher.util

object Constants {
    // Package name
    const val PACKAGE_NAME = "com.altvlauncher"

    // HTTP media receiver port
    const val MEDIA_RECEIVER_PORT = 8080

    // Brightness levels (0-100)
    const val BRIGHTNESS_MIN = 0
    const val BRIGHTNESS_MAX = 100
    const val BRIGHTNESS_DEFAULT = 100

    // HUD timeout in milliseconds
    const val BRIGHTNESS_HUD_TIMEOUT_MS = 3000

    // Image cache limits (bytes) - conservative for 2 GB RAM
    const val IMAGE_CACHE_MAX_SIZE_BYTES = 20L * 1024 * 1024 // 20 MB
    const val IMAGE_CACHE_MAX_COUNT = 60

    // Backup file name
    const val BACKUP_FILE_NAME = "altvlauncher_backup.json"

    // Device profile types
    object Profile {
        const val TV = "tv"
        const val TV_BOX = "tv_box"
    }
}