package com.example.easypay.data.repository

import com.example.easypay.data.models.AuthResponse
import com.example.easypay.data.models.LoginRequest
import com.example.easypay.data.network.EasyPayApi
import com.example.easypay.utils.BankingErrorMapper
import com.example.easypay.utils.TokenManager
import retrofit2.Response

class AuthRepository(
    private val api: EasyPayApi,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val authData = response.body()!!
                if (authData.access != null && authData.refresh != null) {
                    tokenManager.saveTokens(authData.access, authData.refresh)
                }
                Result.success(authData)
            } else {
                val errorMsg = BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun register(
        email: String,
        password: String,
        passwordConfirmation: String,
        displayName: String
    ): Result<AuthResponse> {
        return try {
            val response = api.register(
                com.example.easypay.data.models.RegisterRequest(
                    email = email,
                    password = password,
                    passwordConfirmation = passwordConfirmation,
                    displayName = displayName
                )
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun verifyEmail(token: String): Result<Boolean> {
        return try {
            val response = api.verifyEmail(token)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                val errorMsg = BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }
}
