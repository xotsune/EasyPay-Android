package com.example.easypay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easypay.data.models.*
import com.example.easypay.data.repository.MainRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MainRepository) : ViewModel() {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _wallets = MutableStateFlow<List<Wallet>>(emptyList())
    val wallets: StateFlow<List<Wallet>> = _wallets.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    private val _incomingRequests = MutableStateFlow<List<MoneyRequestItem>>(emptyList())
    val incomingRequests: StateFlow<List<MoneyRequestItem>> = _incomingRequests.asStateFlow()

    private val _outgoingRequests = MutableStateFlow<List<MoneyRequestItem>>(emptyList())
    val outgoingRequests: StateFlow<List<MoneyRequestItem>> = _outgoingRequests.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isContactsLoading = MutableStateFlow(false)
    val isContactsLoading: StateFlow<Boolean> = _isContactsLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _contactsError = MutableStateFlow<String?>(null)
    val contactsError: StateFlow<String?> = _contactsError.asStateFlow()

    private val _processingRequestIds = MutableStateFlow<Set<String>>(emptySet())
    val processingRequestIds: StateFlow<Set<String>> = _processingRequestIds.asStateFlow()

    private val _selectedWalletIndex = MutableStateFlow(0)
    val selectedWalletIndex: StateFlow<Int> = _selectedWalletIndex.asStateFlow()

    private val _sessionExpired = MutableSharedFlow<Unit>()
    val sessionExpired = _sessionExpired.asSharedFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val profileRes = repository.getProfile()
            if (profileRes.isSuccess) {
                _profile.value = profileRes.getOrNull()
            } else {
                // Keep session alive on transient network errors, but surface clear feedback to user
                _errorMessage.value = profileRes.exceptionOrNull()?.message
                    ?: "We couldn't load your account details. Please try again."
                _isLoading.value = false
                return@launch
            }

            val walletsRes = repository.getWallets()
            if (walletsRes.isSuccess) {
                val fetchedWallets = walletsRes.getOrDefault(emptyList())
                _wallets.value = fetchedWallets
                if (fetchedWallets.isNotEmpty()) {
                    val safeIndex = _selectedWalletIndex.value.coerceIn(0, fetchedWallets.lastIndex)
                    _selectedWalletIndex.value = safeIndex
                    loadTransactionsForWallet(fetchedWallets[safeIndex].id)
                }
            } else {
                _errorMessage.value = walletsRes.exceptionOrNull()?.message
            }

            val reqRes = repository.getIncomingRequests()
            if (reqRes.isSuccess) _incomingRequests.value = reqRes.getOrDefault(emptyList())

            val outReqRes = repository.getOutgoingRequests()
            if (outReqRes.isSuccess) _outgoingRequests.value = outReqRes.getOrDefault(emptyList())

            val notifRes = repository.getNotifications()
            if (notifRes.isSuccess) _notifications.value = notifRes.getOrDefault(emptyList())

            val contactsRes = repository.getContacts()
            if (contactsRes.isSuccess) _contacts.value = contactsRes.getOrDefault(emptyList())

            _isLoading.value = false
        }
    }

    fun onWalletSelected(index: Int) {
        if (index == _selectedWalletIndex.value) return
        val wallet = _wallets.value.getOrNull(index) ?: return
        _selectedWalletIndex.value = index
        viewModelScope.launch {
            loadTransactionsForWallet(wallet.id)
        }
    }

    private suspend fun loadTransactionsForWallet(walletId: String) {
        val transRes = repository.getTransactions(walletId)
        if (transRes.isSuccess) {
            _transactions.value = transRes.getOrDefault(emptyList())
        }
    }

    fun loadContacts() {
        viewModelScope.launch {
            _isContactsLoading.value = true
            _contactsError.value = null
            val contactsRes = repository.getContacts()
            if (contactsRes.isSuccess) {
                _contacts.value = contactsRes.getOrDefault(emptyList())
            } else {
                _contactsError.value = contactsRes.exceptionOrNull()?.message
                    ?: "We couldn't load your contacts. Please try again."
            }
            _isContactsLoading.value = false
        }
    }

    fun addContact(targetUser: String, nickname: String?, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.addContact(
                targetUser.trim(),
                if (nickname.isNullOrBlank()) null else nickname.trim()
            )
            if (res.isSuccess) {
                loadContacts()
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message)
            }
        }
    }

    fun acceptRequest(requestId: String, onResult: (Boolean, String?) -> Unit) {
        if (requestId in _processingRequestIds.value) return
        viewModelScope.launch {
            _processingRequestIds.value = _processingRequestIds.value + requestId
            try {
                val key = java.util.UUID.randomUUID().toString()
                val res = repository.acceptRequest(requestId, key)
                if (res.isSuccess) {
                    loadDashboardData()
                    onResult(true, null)
                } else {
                    onResult(false, res.exceptionOrNull()?.message)
                }
            } finally {
                _processingRequestIds.value = _processingRequestIds.value - requestId
            }
        }
    }

    fun rejectRequest(requestId: String, onResult: (Boolean, String?) -> Unit) {
        if (requestId in _processingRequestIds.value) return
        viewModelScope.launch {
            _processingRequestIds.value = _processingRequestIds.value + requestId
            try {
                val res = repository.rejectRequest(requestId)
                if (res.isSuccess) {
                    loadDashboardData()
                    onResult(true, null)
                } else {
                    onResult(false, res.exceptionOrNull()?.message)
                }
            } finally {
                _processingRequestIds.value = _processingRequestIds.value - requestId
            }
        }
    }

    fun updateProfile(displayName: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.updateProfile(displayName.trim())
            if (res.isSuccess) {
                _profile.value = res.getOrNull()
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message)
            }
        }
    }

    fun updateContact(contactId: String, nickname: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.updateContact(contactId, nickname.trim())
            if (res.isSuccess) {
                loadContacts()
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message)
            }
        }
    }

    fun deleteContact(contactId: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteContact(contactId)
            if (res.isSuccess) {
                loadContacts()
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message)
            }
        }
    }

    fun cancelRequest(requestId: String, onResult: (Boolean, String?) -> Unit) {
        if (requestId in _processingRequestIds.value) return
        viewModelScope.launch {
            _processingRequestIds.value = _processingRequestIds.value + requestId
            try {
                val res = repository.cancelMoneyRequest(requestId)
                if (res.isSuccess) {
                    loadDashboardData()
                    onResult(true, null)
                } else {
                    onResult(false, res.exceptionOrNull()?.message)
                }
            } finally {
                _processingRequestIds.value = _processingRequestIds.value - requestId
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            val res = repository.markNotificationRead(id)
            if (res.isSuccess) {
                _notifications.value = _notifications.value.map { item ->
                    if (item.id == id) item.copy(isRead = true) else item
                }
            }
            loadDashboardData()
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val res = repository.markAllNotificationsRead()
            if (res.isSuccess) {
                _notifications.value = _notifications.value.map { it.copy(isRead = true) }
            }
            loadDashboardData()
        }
    }
}
