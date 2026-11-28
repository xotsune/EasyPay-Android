package com.example.easypay.data.models

import com.google.gson.annotations.SerializedName

data class Wallet(
    val id: String,
    @SerializedName("currency_code") val currencyCode: String,
    val balance: String
)

data class TransferRequest(
    @SerializedName("sender_wallet_id") val senderWalletId: String,
    @SerializedName("receiver_wallet_id") val receiverWalletId: String? = null,
    @SerializedName("receiver_contact_id") val receiverContactId: String? = null,
    val amount: String,
    val currency: String
)

data class MoneyRequestPayload(
    @SerializedName("requested_from") val requestedFrom: String,
    val amount: String,
    val currency: String
)

data class Transaction(
    @SerializedName("transaction_id") val transactionId: String,
    @SerializedName("transaction_type") val type: String,
    val status: String,
    val amount: String,
    val currency: String,
    val direction: String,
    @SerializedName("created_at") val createdAt: String,
    val counterparty: Counterparty? = null,
    val description: String? = null
)

data class Counterparty(
    val id: String,
    @SerializedName("display_name") val displayName: String
)

data class PaginatedResponse<T>(
    val count: Int,
    val results: List<T>
)

data class Contact(
    val id: String,
    val nickname: String?,
    val target: ContactTarget
)

data class AddContactRequest(
    @SerializedName("target_user") val targetUser: String,
    val nickname: String? = null
)

data class MoneyRequestItem(
    val id: String,
    val amount: String,
    val currency: String,
    val status: String,
    @SerializedName("requester_id") val requesterId: String,
    @SerializedName("created_at") val createdAt: String
)

data class ContactTarget(
    val id: String,
    @SerializedName("display_name") val displayName: String,
    val available: Boolean?
)

data class NotificationItem(
    val id: String,
    val type: String,
    @SerializedName("title_key") val titleKey: String,
    @SerializedName("message_key") val messageKey: String,
    @SerializedName("is_read") val isRead: Boolean,
    @SerializedName("created_at") val createdAt: String
)
