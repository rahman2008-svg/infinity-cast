package com.example.model

enum class DeviceType(val displayName: String) {
    CHROMECAST("Google Chromecast"),
    ROKU("Roku TV"),
    FIRE_TV("Amazon Fire TV"),
    SAMSUNG("Samsung Smart TV"),
    LG("LG ThinQ TV"),
    SONY("Sony Bravia"),
    XBOX("Xbox DLNA"),
    GENERIC_DLNA("DLNA Device")
}

data class CastDevice(
    val id: String,
    val name: String,
    val ipAddress: String,
    val type: DeviceType,
    val isConnected: Boolean = false
)

enum class MediaCategory {
    VIDEO, PHOTO, MUSIC, FILE
}

data class MediaItem(
    val id: String,
    val title: String,
    val path: String, // Web URL or local file path
    val folder: String = "All",
    val duration: String? = null, // e.g., "03:45"
    val size: String = "Unknown size",
    val mimeType: String = "",
    val category: MediaCategory
)

data class WebBookmark(
    val name: String,
    val url: String
)
