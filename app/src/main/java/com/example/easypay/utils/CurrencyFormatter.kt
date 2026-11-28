package com.example.easypay.utils

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {

    private val numberFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))

    fun currencySymbol(currencyCode: String): String {
        return when (currencyCode.uppercase(Locale.US)) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            "CHF" -> "CHF "
            "CAD" -> "CA$"
            "AUD" -> "A$"
            "SGD" -> "S$"
            "VND" -> "₫"
            else -> "${currencyCode.uppercase(Locale.US)} "
        }
    }

    fun formatAmount(amount: String, currencyCode: String): String {
        val formattedNumber = formatRawNumber(amount)
        val symbol = currencySymbol(currencyCode)
        return "$symbol$formattedNumber"
    }

    fun formatSignedAmount(amount: String, currencyCode: String, isIncoming: Boolean): String {
        val sign = if (isIncoming) "+" else "−"
        return "$sign${formatAmount(amount, currencyCode)}"
    }

    fun formatRawNumber(amount: String): String {
        val cleaned = amount.trim().replace(",", "")
        return try {
            val value = BigDecimal(cleaned).abs()
            numberFormat.format(value)
        } catch (_: Exception) {
            if (cleaned.isEmpty()) "0.00" else cleaned
        }
    }

    fun parseAmountOrNull(amount: String): BigDecimal? {
        val cleaned = amount.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        return try {
            BigDecimal(cleaned)
        } catch (_: Exception) {
            null
        }
    }

    fun formatShortDate(isoDate: String): String {
        if (isoDate.length < 10) return isoDate
        val datePart = isoDate.take(10)
        val parts = datePart.split("-")
        if (parts.size != 3) return datePart
        val year = parts[0]
        val month = when (parts[1]) {
            "01" -> "Jan"
            "02" -> "Feb"
            "03" -> "Mar"
            "04" -> "Apr"
            "05" -> "May"
            "06" -> "Jun"
            "07" -> "Jul"
            "08" -> "Aug"
            "09" -> "Sep"
            "10" -> "Oct"
            "11" -> "Nov"
            "12" -> "Dec"
            else -> parts[1]
        }
        val day = parts[2].toIntOrNull()?.toString() ?: parts[2]
        return "$day $month $year"
    }

    fun formatDateTime(isoDate: String): String {
        if (isoDate.isBlank()) return "—"
        val date = formatShortDate(isoDate)
        val time = if (isoDate.contains("T") && isoDate.length >= 16) {
            isoDate.substringAfter("T").take(5)
        } else {
            ""
        }
        return if (time.isNotEmpty()) "$date · $time" else date
    }

    fun formatShortId(id: String): String {
        if (id.length <= 14) return id
        return "${id.take(8)}…${id.takeLast(4)}"
    }

    fun formatTransactionType(rawType: String): String {
        return rawType
            .replace('_', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.lowercase(Locale.US).replaceFirstChar { it.uppercase(Locale.US) }
            }
            .ifBlank { "Transfer" }
    }

    fun initialsFor(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words[0].take(2).uppercase(Locale.US)
            else -> "${words.first().first()}${words.last().first()}".uppercase(Locale.US)
        }
    }
}
