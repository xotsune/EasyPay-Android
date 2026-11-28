package com.example.easypay

import com.example.easypay.ui.screens.transfer.sanitizeDecimalInput
import com.example.easypay.utils.BankingErrorMapper
import com.example.easypay.utils.CurrencyFormatter
import com.example.easypay.utils.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class BankingUtilsTest {

    @Test
    fun currencyFormatter_formatsMultipleCurrenciesAndSigns() {
        assertEquals("$1,250.50", CurrencyFormatter.formatAmount("1250.5", "USD"))
        assertEquals("€89.00", CurrencyFormatter.formatAmount("89", "EUR"))
        assertEquals("£42.10", CurrencyFormatter.formatAmount("42.10", "GBP"))
        assertEquals("CHF 500.00", CurrencyFormatter.formatAmount("500", "CHF"))
        assertEquals("+$120.00", CurrencyFormatter.formatSignedAmount("120", "USD", isIncoming = true))
        assertEquals("−€45.25", CurrencyFormatter.formatSignedAmount("45.25", "EUR", isIncoming = false))
    }

    @Test
    fun currencyFormatter_formatsDatesIdsAndInitials() {
        assertEquals("26 Nov 2026", CurrencyFormatter.formatShortDate("2026-11-26T14:35:00Z"))
        assertEquals("26 Nov 2026 · 14:35", CurrencyFormatter.formatDateTime("2026-11-26T14:35:00Z"))
        assertEquals("12345678…abcd", CurrencyFormatter.formatShortId("12345678-9999-4444-8888-11112222abcd"))
        assertEquals("AM", CurrencyFormatter.initialsFor("Alex Morgan"))
        assertEquals("AL", CurrencyFormatter.initialsFor("Alex"))
        assertEquals("P2p Transfer", CurrencyFormatter.formatTransactionType("p2p_transfer"))
    }

    @Test
    fun sanitizeDecimalInput_keepsValidMoneyShape() {
        assertEquals("123.45", sanitizeDecimalInput("123.4567"))
        assertEquals("90.5", sanitizeDecimalInput("$90..5abc"))
        assertEquals("100", sanitizeDecimalInput("100"))
    }

    @Test
    fun errorMapper_neverExposesRawHtmlOrTechnicalExceptions() {
        val htmlError = BankingErrorMapper.mapError(500, "<html><body>Traceback: KeyError</body></html>")
        assertFalse(htmlError.contains("<html>"))
        assertFalse(htmlError.contains("Traceback"))

        val timeoutMsg = BankingErrorMapper.mapException(SocketTimeoutException("Read timed out"))
        assertTrue(timeoutMsg.contains("transaction history", ignoreCase = true))

        val offlineMsg = BankingErrorMapper.mapException(UnknownHostException("Unable to resolve host"))
        assertTrue(offlineMsg.contains("internet connection", ignoreCase = true))

        val rawException = BankingErrorMapper.mapException(RuntimeException("retrofit2.HttpException: 500"))
        assertFalse(rawException.contains("retrofit2"))
    }

    @Test
    fun errorMapper_mapsFriendlyBankingResponses() {
        val insufficient = BankingErrorMapper.mapError(409, """{"detail":"Insufficient funds"}""")
        assertTrue(insufficient.contains("available balance", ignoreCase = true))

        val uuidErr = BankingErrorMapper.mapError(400, """{"receiver_wallet_id":["Must be a valid UUID."]}""")
        assertFalse(uuidErr.contains("receiver_wallet_id"))
        assertTrue(uuidErr.contains("ID format", ignoreCase = true))

        val wallet404 = BankingErrorMapper.mapError(404, """{"detail":"Wallet not found"}""")
        assertTrue(wallet404.contains("wallet", ignoreCase = true))

        val selfTransfer = BankingErrorMapper.mapError(400, """{"detail":"Cannot transfer to self"}""")
        assertTrue(selfTransfer.contains("own account", ignoreCase = true))

        val passwordCommon = BankingErrorMapper.mapError(400, """{"password":["This password is too common."]}""")
        assertTrue(passwordCommon.contains("stronger", ignoreCase = true))

        val rateLimited = BankingErrorMapper.mapError(429, null)
        assertTrue(rateLimited.contains("security", ignoreCase = true))
    }

    @Test
    fun themeMode_roundTripsStorageValue() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageValue("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageValue("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("unknown"))
    }
}
