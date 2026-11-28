package com.example.easypay.utils

import android.content.Context

enum class ThemeMode(val storageValue: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromStorageValue(value: String?): ThemeMode {
            return entries.find { it.storageValue == value } ?: SYSTEM
        }
    }
}

class ThemePreferenceManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "easypay_ui_preferences",
        Context.MODE_PRIVATE
    )

    fun getThemeMode(): ThemeMode {
        return ThemeMode.fromStorageValue(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.storageValue))
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageValue).apply()
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
