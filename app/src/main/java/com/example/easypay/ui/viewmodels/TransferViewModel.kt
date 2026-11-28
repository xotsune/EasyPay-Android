package com.example.easypay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easypay.data.models.Contact
import com.example.easypay.data.models.MoneyRequestPayload
import com.example.easypay.data.models.TransferRequest
import com.example.easypay.data.models.Wallet
import com.example.easypay.data.repository.MainRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed class TransferState {
    object Idle : TransferState()
    object Loading : TransferState()
    object Success : TransferState()
    data class Error(val message: String) : TransferState()
}

class TransferViewModel(private val repository: MainRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<TransferState>(TransferState.Idle)
    val uiState: StateFlow<TransferState> = _uiState.asStateFlow()

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    private val _wallets = MutableStateFlow<List<Wallet>>(emptyList())
    val wallets: StateFlow<List<Wallet>> = _wallets.asStateFlow()

    private val _isLoadingData = MutableStateFlow(false)
    val isLoadingData: StateFlow<Boolean> = _isLoadingData.asStateFlow()

    private val _dataError = MutableStateFlow<String?>(null)
    val dataError: StateFlow<String?> = _dataError.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _isLoadingData.value = true
            _dataError.value = null

            val contactsRes = repository.getContacts()
            if (contactsRes.isSuccess) _contacts.value = contactsRes.getOrDefault(emptyList())

            val walletsRes = repository.getWallets()
            if (walletsRes.isSuccess) {
                _wallets.value = walletsRes.getOrDefault(emptyList())
            } else {
                _dataError.value = walletsRes.exceptionOrNull()?.message
                    ?: "We couldn't load your wallets. Please try again."
            }

            _isLoadingData.value = false
        }
    }

    fun sendMoney(senderWalletId: String, recipientInput: String, amount: String, currency: String = "USD") {
        if (_uiState.value is TransferState.Loading) return

        val cleanedRecipient = recipientInput.trim()
        val cleanedAmount = amount.trim()

        _uiState.value = TransferState.Loading
        viewModelScope.launch {
            // Ensure contacts list is loaded so we can match recipientInput against contact or user IDs
            if (_contacts.value.isEmpty()) {
                val contactsRes = repository.getContacts()
                if (contactsRes.isSuccess) _contacts.value = contactsRes.getOrDefault(emptyList())
            }

            val contactsList = _contacts.value
            var matchedContact = contactsList.find {
                it.id.equals(cleanedRecipient, ignoreCase = true) ||
                    it.target.id.equals(cleanedRecipient, ignoreCase = true) ||
                    it.nickname?.equals(cleanedRecipient, ignoreCase = true) == true ||
                    it.target.displayName.equals(cleanedRecipient, ignoreCase = true)
            }

            // If not in contacts, but recipientInput is a User UUID (from a bottom sheet or input),
            // attempt auto-linking as a contact to obtain a valid receiver_contact_id
            if (matchedContact == null && cleanedRecipient.length == 36 && cleanedRecipient.contains("-")) {
                val addContactRes = repository.addContact(targetUser = cleanedRecipient, nickname = null)
                if (addContactRes.isSuccess) {
                    matchedContact = addContactRes.getOrNull()
                    val refreshContactsRes = repository.getContacts()
                    if (refreshContactsRes.isSuccess) {
                        _contacts.value = refreshContactsRes.getOrDefault(emptyList())
                    }
                }
            }

            // Per API contract: use receiverContactId if matched/created as a contact, or receiverWalletId if raw Wallet UUID
            val request = if (matchedContact != null) {
                TransferRequest(
                    senderWalletId = senderWalletId,
                    receiverContactId = matchedContact.id,
                    amount = cleanedAmount,
                    currency = currency
                )
            } else {
                TransferRequest(
                    senderWalletId = senderWalletId,
                    receiverWalletId = cleanedRecipient,
                    amount = cleanedAmount,
                    currency = currency
                )
            }

            val key = UUID.randomUUID().toString()
            val result = repository.sendMoney(key, request)
            if (result.isSuccess) {
                _uiState.value = TransferState.Success
            } else {
                val errorMsg = result.exceptionOrNull()?.message
                    ?: "Unable to complete transfer. Please check your balance and recipient ID."
                _uiState.value = TransferState.Error(errorMsg)
            }
        }
    }

    fun requestMoney(requestedFromInput: String, amount: String, currency: String = "USD") {
        if (_uiState.value is TransferState.Loading) return

        val cleanedInput = requestedFromInput.trim()
        val cleanedAmount = amount.trim()

        _uiState.value = TransferState.Loading
        viewModelScope.launch {
            val contactsResult = repository.getContacts()
            val contacts = contactsResult.getOrDefault(_contacts.value)

            val matchedContact = contacts.find {
                it.id == cleanedInput ||
                    it.target.id == cleanedInput ||
                    it.nickname.equals(cleanedInput, ignoreCase = true) ||
                    it.target.displayName.equals(cleanedInput, ignoreCase = true)
            }

            val targetUserId = matchedContact?.target?.id ?: cleanedInput

            val request = MoneyRequestPayload(
                requestedFrom = targetUserId,
                amount = cleanedAmount,
                currency = currency
            )
            val key = UUID.randomUUID().toString()
            val result = repository.requestMoney(key, request)
            if (result.isSuccess) {
                _uiState.value = TransferState.Success
            } else {
                _uiState.value = TransferState.Error(
                    result.exceptionOrNull()?.message
                        ?: "Unable to send money request. Please check the recipient ID and try again."
                )
            }
        }
    }

    fun clearError() {
        if (_uiState.value is TransferState.Error) {
            _uiState.value = TransferState.Idle
        }
    }

    fun resetState() {
        _uiState.value = TransferState.Idle
    }
}
