package com.example.easypay.data.repository

import com.example.easypay.data.models.*
import com.example.easypay.data.network.EasyPayApi
import com.example.easypay.utils.BankingErrorMapper

class MainRepository(private val api: EasyPayApi) {

    suspend fun getProfile(): Result<UserProfile> {
        return try {
            val response = api.getProfile()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun getWallets(): Result<List<Wallet>> {
        return try {
            val response = api.getWallets()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun getTransactions(walletId: String? = null): Result<List<Transaction>> {
        return try {
            val response = api.getTransactions(walletId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.results)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun getContacts(): Result<List<Contact>> {
        return try {
            val response = api.getContacts()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.results)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun addContact(targetUser: String, nickname: String?): Result<Contact> {
        return try {
            val response = api.addContact(AddContactRequest(targetUser, nickname))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun getIncomingRequests(): Result<List<MoneyRequestItem>> {
        return try {
            val response = api.getIncomingRequests()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.results)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun acceptRequest(requestId: String, idempotencyKey: String): Result<Boolean> {
        return try {
            val response = api.acceptMoneyRequest(requestId, idempotencyKey)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun rejectRequest(requestId: String): Result<Boolean> {
        return try {
            val response = api.rejectMoneyRequest(requestId)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun sendMoney(idempotencyKey: String, request: TransferRequest): Result<Boolean> {
        return try {
            val response = api.sendMoney(idempotencyKey, request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }
    
    suspend fun requestMoney(idempotencyKey: String, request: MoneyRequestPayload): Result<Boolean> {
        return try {
            val response = api.requestMoney(idempotencyKey, request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun updateProfile(displayName: String): Result<UserProfile> {
        return try {
            val response = api.updateProfile(mapOf("display_name" to displayName))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun getOutgoingRequests(): Result<List<MoneyRequestItem>> {
        return try {
            val response = api.getOutgoingRequests()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.results)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun cancelMoneyRequest(requestId: String): Result<Boolean> {
        return try {
            val response = api.cancelMoneyRequest(requestId)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun getNotifications(): Result<List<NotificationItem>> {
        return try {
            val response = api.getNotifications()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.results)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun markNotificationRead(id: String): Result<Boolean> {
        return try {
            val response = api.markNotificationRead(id)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun markAllNotificationsRead(): Result<Boolean> {
        return try {
            val response = api.markAllNotificationsRead()
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun updateContact(contactId: String, nickname: String): Result<Contact> {
        return try {
            val response = api.updateContact(contactId, mapOf("nickname" to nickname))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }

    suspend fun deleteContact(contactId: String): Result<Boolean> {
        return try {
            val response = api.deleteContact(contactId)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception(BankingErrorMapper.mapError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(Exception(BankingErrorMapper.mapException(e)))
        }
    }
}
