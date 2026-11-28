package com.example.easypay.utils

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secret_shared_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveTokens(accessToken: String, refreshToken: String) {
        sharedPreferences.edit()
            .putString("ACCESS_TOKEN", accessToken)
            .putString("REFRESH_TOKEN", refreshToken)
            .apply()
    }

    fun getAccessToken(): String? {
        return sharedPreferences.getString("ACCESS_TOKEN", null)
    }

    fun getRefreshToken(): String? {
        return sharedPreferences.getString("REFRESH_TOKEN", null)
    }

    fun isFirstTimeUser(): Boolean {
        return sharedPreferences.getBoolean("IS_FIRST_TIME", true)
    }

    fun setFirstTimeUserCompleted() {
        sharedPreferences.edit()
            .putBoolean("IS_FIRST_TIME", false)
            .apply()
    }

    fun clearTokens() {
        // Keep the IS_FIRST_TIME flag intact when logging out
        val isFirstTime = isFirstTimeUser()
        sharedPreferences.edit().clear().apply()
        sharedPreferences.edit().putBoolean("IS_FIRST_TIME", isFirstTime).apply()
    }
}
