package com.example.util

import android.content.Context
import android.content.SharedPreferences
import com.example.WorkshopApplication

object SettingsManager {
    private val prefs: SharedPreferences by lazy {
        WorkshopApplication.instance.getSharedPreferences("workshop_settings", Context.MODE_PRIVATE)
    }

    var apiKey: String
        get() = prefs.getString("api_key", "RNR_MOBILE_v1_rQ7n4Vj2zL9pX6tM8cK1aS5yH3uW0eN4dF7bJ2qP9mT6xR1") ?: "RNR_MOBILE_v1_rQ7n4Vj2zL9pX6tM8cK1aS5yH3uW0eN4dF7bJ2qP9mT6xR1"
        set(value) = prefs.edit().putString("api_key", value).apply()

    var baseUrl: String
        get() = prefs.getString("base_url", "https://rignrepair.com.au/api/mobile/") ?: "https://rignrepair.com.au/api/mobile/"
        set(value) {
            val url = if (value.endsWith("/")) value else "$value/"
            prefs.edit().putString("base_url", url).apply()
        }
}
