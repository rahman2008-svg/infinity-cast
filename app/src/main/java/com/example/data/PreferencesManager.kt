package com.example.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("infinity_cast_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TERMS_ACCEPTED = "terms_accepted"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_AUTO_DETECT = "auto_detect_tv"
        private const val KEY_STREAM_QUALITY = "stream_quality"
        private const val KEY_AUDIO_QUALITY = "audio_quality"
        private const val KEY_IS_PREMIUM = "is_premium"
    }

    var termsAccepted: Boolean
        get() = prefs.getBoolean(KEY_TERMS_ACCEPTED, false)
        set(value) = prefs.edit().putBoolean(KEY_TERMS_ACCEPTED, value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, true) // default to dark theme for premium vibe
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "English") ?: "English"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var autoDetectTv: Boolean
        get() = prefs.getBoolean(KEY_AUTO_DETECT, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_DETECT, value).apply()

    var streamQuality: String
        get() = prefs.getString(KEY_STREAM_QUALITY, "1080p (Ultra HD)") ?: "1080p (Ultra HD)"
        set(value) = prefs.edit().putString(KEY_STREAM_QUALITY, value).apply()

    var audioQuality: String
        get() = prefs.getString(KEY_AUDIO_QUALITY, "High (320kbps)") ?: "High (320kbps)"
        set(value) = prefs.edit().putString(KEY_AUDIO_QUALITY, value).apply()

    var isPremium: Boolean
        get() = prefs.getBoolean(KEY_IS_PREMIUM, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_PREMIUM, value).apply()
}
