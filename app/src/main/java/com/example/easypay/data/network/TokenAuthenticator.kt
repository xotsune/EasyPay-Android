package com.example.easypay.data.network

import com.example.easypay.utils.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.easypay.data.models.RefreshRequest
import java.util.concurrent.TimeUnit
import android.util.Log

class TokenAuthenticator(private val tokenManager: TokenManager) : Authenticator {

    // On Linux with Docker Desktop, use the host's LAN IP address
    private val BASE_URL = com.example.easypay.BuildConfig.BASE_URL

    override fun authenticate(route: Route?, response: Response): Request? {
        // Prevent infinite loops if the refresh call itself returns 401
        if (response.request.url.encodedPath.contains("/auth/refresh")) {
            tokenManager.clearTokens() // Hard logout if refresh token is dead
            return null
        }

        val refreshToken = tokenManager.getRefreshToken() ?: return null

        val newToken = runBlocking {
            try {
                // We need a dedicated OkHttpClient/Retrofit instance for the refresh call
                // to avoid triggering this authenticator recursively
                val okHttpClient = OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .build()

                val retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                val authApi = retrofit.create(EasyPayApi::class.java)

                val refreshResponse = authApi.refresh(RefreshRequest(refreshToken))

                if (refreshResponse.isSuccessful) {
                    val authResponse = refreshResponse.body()
                    if (authResponse != null) {
                        tokenManager.saveTokens(authResponse.access ?: "", authResponse.refresh ?: "")
                        authResponse.access
                    } else null
                } else {
                    Log.e("TokenAuthenticator", "Refresh failed with code: ${refreshResponse.code()}")
                    tokenManager.clearTokens()
                    null
                }
            } catch (e: Exception) {
                Log.e("TokenAuthenticator", "Refresh threw exception", e)
                null
            }
        }

        return if (newToken != null) {
            response.request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()
        } else {
            null
        }
    }
}
