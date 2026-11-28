package com.example.easypay.utils

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object BankingErrorMapper {

    fun mapError(statusCode: Int, rawBody: String?): String {
        val parsedMsg = parseJsonBody(rawBody)

        return when (statusCode) {
            400, 422 -> mapValidationOrKeywordError(parsedMsg)
            401 -> "Your session has expired or your email and password don't match. Please try signing in again."
            403 -> "You don't have permission to complete this action."
            404 -> map404Error(parsedMsg)
            409 -> map409Error(parsedMsg)
            429 -> "Too many attempts were made. For your security, please wait a moment and try again."
            500, 502, 503, 504 -> "Our banking service is temporarily unavailable. Please try again in a few moments."
            else -> mapValidationOrKeywordError(parsedMsg)
        }
    }

    fun mapException(e: Throwable): String {
        if (e is SocketTimeoutException) {
            return "The request took too long to respond. Please check your transaction history before trying again."
        }
        if (e is UnknownHostException || e is ConnectException) {
            return "Unable to reach EasyPay right now. Please check your internet connection and try again."
        }

        val message = e.message.orEmpty()
        return when {
            message.contains("Unable to resolve host", ignoreCase = true) ||
                message.contains("Failed to connect", ignoreCase = true) ||
                message.contains("ConnectException", ignoreCase = true) ||
                message.contains("UnknownHostException", ignoreCase = true) ||
                e is IOException -> {
                "Unable to connect. Please check your internet connection and try again."
            }
            message.contains("timeout", ignoreCase = true) ||
                message.contains("SocketTimeoutException", ignoreCase = true) -> {
                "The connection timed out. Please check your transaction history before retrying."
            }
            else -> sanitizeFallback(message)
        }
    }

    private fun parseJsonBody(rawBody: String?): String {
        if (rawBody.isNullOrBlank()) return ""
        val trimmed = rawBody.trim()
        if (trimmed.startsWith("<")) {
            // Never expose raw HTML error pages from Django/proxy
            return ""
        }
        return try {
            val root = JsonParser.parseString(trimmed)
            if (!root.isJsonObject) return ""
            val obj = root.asJsonObject

            when {
                obj.has("detail") -> extractMessage(obj.get("detail"))
                obj.has("message") -> extractMessage(obj.get("message"))
                obj.has("error") -> {
                    val errEl = obj.get("error")
                    if (errEl != null && errEl.isJsonObject && errEl.asJsonObject.has("message")) {
                        extractMessage(errEl.asJsonObject.get("message"))
                    } else {
                        extractMessage(errEl)
                    }
                }
                else -> {
                    val entry = obj.entrySet().firstOrNull() ?: return ""
                    val humanField = humanizeFieldName(entry.key)
                    val detail = extractMessage(entry.value)
                    if (detail.isBlank()) {
                        ""
                    } else if (humanField.isNotBlank() && !detail.contains(humanField, ignoreCase = true)) {
                        "$humanField: $detail"
                    } else {
                        detail
                    }
                }
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractMessage(element: JsonElement?): String {
        if (element == null || element.isJsonNull) return ""
        return when {
            element.isJsonPrimitive -> element.asString
            element.isJsonArray -> {
                val arr = element.asJsonArray
                if (arr.size() > 0) extractMessage(arr.get(0)) else ""
            }
            element.isJsonObject -> {
                val obj = element.asJsonObject
                when {
                    obj.has("message") -> extractMessage(obj.get("message"))
                    obj.has("detail") -> extractMessage(obj.get("detail"))
                    else -> ""
                }
            }
            else -> ""
        }
    }

    private fun humanizeFieldName(rawKey: String): String {
        return when (rawKey.lowercase()) {
            "non_field_errors", "detail", "error" -> ""
            "email" -> "Email"
            "password" -> "Password"
            "password_confirmation" -> "Confirm password"
            "display_name" -> "Display name"
            "sender_wallet_id" -> "Source wallet"
            "receiver_wallet_id" -> "Recipient wallet ID"
            "receiver_contact_id" -> "Recipient contact"
            "requested_from" -> "Recipient user ID"
            "target_user" -> "Contact user ID"
            "amount" -> "Amount"
            "currency" -> "Currency"
            "nickname" -> "Nickname"
            "token" -> "Verification code"
            else -> rawKey.replace('_', ' ').replaceFirstChar { it.uppercase() }
        }
    }

    private fun map404Error(msg: String): String {
        return when {
            msg.contains("wallet", ignoreCase = true) ->
                "We couldn't find a wallet matching that ID. Please double-check it and try again."
            msg.contains("contact", ignoreCase = true) ->
                "We couldn't find that contact. They may have already been removed."
            msg.contains("user", ignoreCase = true) || msg.contains("recipient", ignoreCase = true) ->
                "We couldn't find an account with those details. Please check the ID and try again."
            msg.contains("transaction", ignoreCase = true) || msg.contains("transfer", ignoreCase = true) ->
                "We couldn't find that transaction record."
            msg.contains("request", ignoreCase = true) ->
                "This money request could not be found or is no longer available."
            else ->
                "We couldn't find what you're looking for. Please verify the details and try again."
        }
    }

    private fun map409Error(msg: String): String {
        return when {
            msg.contains("insufficient", ignoreCase = true) || msg.contains("funds", ignoreCase = true) ->
                "You don't have enough available balance to complete this transaction."
            msg.contains("idempotency", ignoreCase = true) || msg.contains("duplicate", ignoreCase = true) ->
                "This transaction may already have been submitted. Please check your transaction history first."
            msg.contains("expired", ignoreCase = true) ->
                "This request has expired and can no longer be completed."
            msg.contains("already exists", ignoreCase = true) || msg.contains("already", ignoreCase = true) ->
                "This item already exists in your account."
            else ->
                "This action conflicts with your current account status. Please refresh and try again."
        }
    }

    private fun mapValidationOrKeywordError(msg: String): String {
        if (msg.isBlank()) return "We couldn't process your request. Please check your details and try again."
        return when {
            msg.contains("insufficient", ignoreCase = true) || msg.contains("funds", ignoreCase = true) ->
                "You don't have enough available balance for this transaction."
            msg.contains("UUID", ignoreCase = true) || msg.contains("valid uuid", ignoreCase = true) ->
                "That ID format doesn't look right. Please paste the full ID and try again."
            msg.contains("password", ignoreCase = true) && msg.contains("common", ignoreCase = true) ->
                "This password is too common. Please choose a stronger, more unique password."
            msg.contains("password", ignoreCase = true) && msg.contains("short", ignoreCase = true) ->
                "Your password is too short. Please use at least 8 characters."
            msg.contains("password", ignoreCase = true) && msg.contains("numeric", ignoreCase = true) ->
                "Your password cannot be entirely numbers. Please include letters as well."
            msg.contains("already exists", ignoreCase = true) || msg.contains("already registered", ignoreCase = true) ->
                "An account with this email address already exists. Try signing in instead."
            msg.contains("not active", ignoreCase = true) || msg.contains("unverified", ignoreCase = true) || msg.contains("verify", ignoreCase = true) ->
                "Please verify your email address before signing in."
            msg.contains("self", ignoreCase = true) || msg.contains("yourself", ignoreCase = true) ->
                "You cannot send or request money from your own account."
            msg.contains("positive", ignoreCase = true) || msg.contains("greater than", ignoreCase = true) ->
                "Please enter an amount greater than zero."
            msg.contains("currency", ignoreCase = true) && msg.contains("mismatch", ignoreCase = true) ->
                "The recipient wallet uses a different currency than the selected wallet."
            else -> sanitizeFallback(msg)
        }
    }

    private fun sanitizeFallback(msg: String): String {
        val cleaned = msg.trim()
        if (cleaned.isBlank()) return "Something went wrong. Please try again."
        val looksTechnical = cleaned.contains("Exception", ignoreCase = true) ||
            cleaned.contains("Throwable", ignoreCase = true) ||
            cleaned.contains("retrofit", ignoreCase = true) ||
            cleaned.contains("okhttp", ignoreCase = true) ||
            cleaned.contains("json", ignoreCase = true) ||
            cleaned.contains("traceback", ignoreCase = true) ||
            cleaned.contains("http://", ignoreCase = true) ||
            cleaned.contains("https://", ignoreCase = true) ||
            cleaned.startsWith("{") ||
            cleaned.startsWith("[") ||
            cleaned.startsWith("<") ||
            cleaned.length > 200
        return if (looksTechnical) {
            "Something went wrong on our end. Please try again in a moment."
        } else {
            cleaned
        }
    }
}
