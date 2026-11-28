package com.example.easypay.data.network

import com.example.easypay.data.models.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface EasyPayApi {
    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register/")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("auth/email/verify/confirm/")
    suspend fun verifyEmail(@retrofit2.http.Query("token") token: String): Response<Unit>

    @POST("auth/refresh/")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>

    @POST("auth/logout/")
    suspend fun logout(@Body request: LogoutRequest): Response<Unit>

    @GET("users/me/")
    suspend fun getProfile(): Response<UserProfile>

    @GET("wallets/")
    suspend fun getWallets(): Response<List<Wallet>>

    @POST("transfers/")
    suspend fun sendMoney(
        @retrofit2.http.Header("Idempotency-Key") idempotencyKey: String,
        @Body request: TransferRequest
    ): Response<Any>

    @POST("money-requests/")
    suspend fun requestMoney(
        @retrofit2.http.Header("Idempotency-Key") idempotencyKey: String,
        @Body request: MoneyRequestPayload
    ): Response<Any>

    @GET("transactions/")
    suspend fun getTransactions(@retrofit2.http.Query("wallet_id") walletId: String? = null): Response<PaginatedResponse<Transaction>>

    @GET("contacts/")
    suspend fun getContacts(): Response<PaginatedResponse<Contact>>

    @POST("contacts/")
    suspend fun addContact(@Body request: AddContactRequest): Response<Contact>

    @GET("money-requests/outgoing/")
    suspend fun getOutgoingRequests(): Response<PaginatedResponse<MoneyRequestItem>>

    @GET("money-requests/incoming/")
    suspend fun getIncomingRequests(): Response<PaginatedResponse<MoneyRequestItem>>

    @POST("money-requests/{id}/accept/")
    suspend fun acceptMoneyRequest(
        @retrofit2.http.Path("id") requestId: String,
        @retrofit2.http.Header("Idempotency-Key") idempotencyKey: String,
        @Body body: Map<String, String> = emptyMap()
    ): Response<Any>

    @POST("money-requests/{id}/reject/")
    suspend fun rejectMoneyRequest(
        @retrofit2.http.Path("id") requestId: String,
        @Body body: Map<String, String> = emptyMap()
    ): Response<Any>

    @POST("money-requests/{id}/cancel/")
    suspend fun cancelMoneyRequest(
        @retrofit2.http.Path("id") requestId: String,
        @Body body: Map<String, String> = emptyMap()
    ): Response<Any>

    @GET("notifications/")
    suspend fun getNotifications(): Response<PaginatedResponse<NotificationItem>>

    @POST("notifications/{id}/read/")
    suspend fun markNotificationRead(@retrofit2.http.Path("id") id: String): Response<Any>

    @POST("notifications/read-all/")
    suspend fun markAllNotificationsRead(): Response<Any>

    @retrofit2.http.PATCH("users/me/")
    suspend fun updateProfile(@Body request: Map<String, String>): Response<UserProfile>

    @retrofit2.http.PATCH("contacts/{id}/")
    suspend fun updateContact(@retrofit2.http.Path("id") id: String, @Body request: Map<String, String>): Response<Contact>

    @retrofit2.http.DELETE("contacts/{id}/")
    suspend fun deleteContact(@retrofit2.http.Path("id") id: String): Response<Unit>
}
