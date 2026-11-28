package com.example.easypay.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.easypay.data.models.Contact
import com.example.easypay.data.models.MoneyRequestItem
import com.example.easypay.data.models.Transaction
import com.example.easypay.ui.components.*
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.ui.viewmodels.MainViewModel
import com.example.easypay.utils.CurrencyFormatter
import kotlinx.coroutines.launch

private sealed class PendingRequestAction {
    data class Accept(val item: MoneyRequestItem, val requesterLabel: String) : PendingRequestAction()
    data class Reject(val item: MoneyRequestItem, val requesterLabel: String) : PendingRequestAction()
    data class Cancel(val item: MoneyRequestItem, val targetLabel: String) : PendingRequestAction()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToSendMoney: (String?, String?) -> Unit,
    onNavigateToRequestMoney: (String?, String?) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    val wallets by viewModel.wallets.collectAsState()
    val selectedWalletIndex by viewModel.selectedWalletIndex.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val incomingRequests by viewModel.incomingRequests.collectAsState()
    val outgoingRequests by viewModel.outgoingRequests.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val processingRequestIds by viewModel.processingRequestIds.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var isBalanceVisible by rememberSaveable { mutableStateOf(true) }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }
    var pendingDialogAction by remember { mutableStateOf<PendingRequestAction?>(null) }

    val activeWallet = wallets.getOrNull(selectedWalletIndex) ?: wallets.firstOrNull()
    val pendingIncoming = remember(incomingRequests) {
        incomingRequests.filter { it.status.equals("pending", ignoreCase = true) }
    }
    val pendingOutgoing = remember(outgoingRequests) {
        outgoingRequests.filter { it.status.equals("pending", ignoreCase = true) }
    }
    val unreadNotifications = remember(notifications) {
        notifications.count { !it.isRead }
    }

    fun resolveContactLabel(userId: String, contactList: List<Contact>): String {
        val match = contactList.find { it.target.id == userId || it.id == userId }
        return match?.nickname?.takeIf { it.isNotBlank() }
            ?: match?.target?.displayName
            ?: CurrencyFormatter.formatShortId(userId)
    }

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    val ext = EasyPayThemeTokens.colors

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "EasyPay",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.semantics { heading() }
                            )
                            val firstName = profile?.displayName?.trim()?.substringBefore(" ")
                            if (!firstName.isNullOrBlank()) {
                                Text(
                                    text = "Welcome back, $firstName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.loadDashboardData() },
                            enabled = !isLoading,
                            modifier = Modifier.sizeIn(
                                minWidth = EasyPaySpacing.minTouchTarget,
                                minHeight = EasyPaySpacing.minTouchTarget
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh account",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(
                            onClick = onNavigateToNotifications,
                            modifier = Modifier
                                .sizeIn(
                                    minWidth = EasyPaySpacing.minTouchTarget,
                                    minHeight = EasyPaySpacing.minTouchTarget
                                )
                                .semantics {
                                    contentDescription = if (unreadNotifications > 0) {
                                        "Notifications, $unreadNotifications unread"
                                    } else {
                                        "Notifications"
                                    }
                                }
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifications > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(
                                                text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        IconButton(
                            onClick = onNavigateToProfile,
                            modifier = Modifier
                                .padding(end = EasyPaySpacing.xxs)
                                .sizeIn(
                                    minWidth = EasyPaySpacing.minTouchTarget,
                                    minHeight = EasyPaySpacing.minTouchTarget
                                )
                                .semantics { contentDescription = "Profile and settings" }
                        ) {
                            val name = profile?.displayName
                            if (!name.isNullOrBlank()) {
                                SwissMonogramAvatar(name = name, size = 34.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
                HorizontalDivider(
                    thickness = EasyPayBorder.hairline,
                    color = ext.subtleDivider
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = EasyPaySpacing.maxContentWidth),
                contentPadding = PaddingValues(
                    start = EasyPaySpacing.screenHorizontal,
                    end = EasyPaySpacing.screenHorizontal,
                    top = EasyPaySpacing.lg,
                    bottom = EasyPaySpacing.xxl
                ),
                verticalArrangement = Arrangement.spacedBy(EasyPaySpacing.sm)
            ) {
                if (errorMessage != null) {
                    item(key = "dashboard_error") {
                        FeedbackBanner(
                            title = "Unable to refresh account",
                            message = errorMessage!!,
                            type = BannerType.Error,
                            actionLabel = "Retry",
                            onAction = { viewModel.loadDashboardData() }
                        )
                        Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                    }
                }

                // Multi-wallet selector (only displayed if user has multiple wallets)
                if (wallets.size > 1) {
                    item(key = "wallet_selector") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(wallets) { index, wallet ->
                                FilterChip(
                                    selected = index == selectedWalletIndex,
                                    onClick = { viewModel.onWalletSelected(index) },
                                    label = {
                                        Text(
                                            text = "${wallet.currencyCode} · ${CurrencyFormatter.formatAmount(wallet.balance, wallet.currencyCode)}",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    shape = RoundedCornerShape(EasyPayRadius.sm)
                                )
                            }
                        }
                    }
                }

                // Hero Balance Card
                item(key = "balance_card") {
                    BalanceCard(
                        walletId = activeWallet?.id ?: "",
                        currencyCode = activeWallet?.currencyCode ?: "USD",
                        balance = activeWallet?.balance ?: "",
                        isLoading = isLoading && wallets.isEmpty(),
                        isBalanceVisible = isBalanceVisible,
                        onToggleBalanceVisibility = { isBalanceVisible = !isBalanceVisible }
                    )
                }

                // Quick Actions Row
                item(key = "quick_actions") {
                    Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                    ) {
                        QuickActionTile(
                            icon = EasyPayIcons.ArrowUpRight,
                            label = "Send",
                            emphasized = true,
                            onClick = { onNavigateToSendMoney(activeWallet?.id, null) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = EasyPayIcons.ArrowDownLeft,
                            label = "Request",
                            onClick = { onNavigateToRequestMoney(activeWallet?.id, null) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = EasyPayIcons.Receipt,
                            label = "History",
                            onClick = onNavigateToHistory,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = EasyPayIcons.People,
                            label = "Contacts",
                            onClick = onNavigateToContacts,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Pending Incoming Requests (Action Required)
                if (pendingIncoming.isNotEmpty()) {
                    item(key = "incoming_header") {
                        Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                        SwissSectionHeader(title = "Requests for you (${pendingIncoming.size})")
                    }
                    items(
                        items = pendingIncoming,
                        key = { "incoming_${it.id}" }
                    ) { req ->
                        val requesterLabel = resolveContactLabel(req.requesterId, contacts)
                        val isBusy = req.id in processingRequestIds
                        IncomingRequestCard(
                            request = req,
                            requesterLabel = requesterLabel,
                            isProcessing = isBusy,
                            onAcceptClick = {
                                pendingDialogAction = PendingRequestAction.Accept(req, requesterLabel)
                            },
                            onRejectClick = {
                                pendingDialogAction = PendingRequestAction.Reject(req, requesterLabel)
                            }
                        )
                    }
                }

                // Pending Outgoing Requests
                if (pendingOutgoing.isNotEmpty()) {
                    item(key = "outgoing_header") {
                        Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                        SwissSectionHeader(title = "Your pending requests (${pendingOutgoing.size})")
                    }
                    items(
                        items = pendingOutgoing,
                        key = { "outgoing_${it.id}" }
                    ) { req ->
                        val targetLabel = resolveContactLabel(req.requesterId, contacts)
                        val isBusy = req.id in processingRequestIds
                        OutgoingRequestCard(
                            request = req,
                            targetLabel = targetLabel,
                            isProcessing = isBusy,
                            onCancelClick = {
                                pendingDialogAction = PendingRequestAction.Cancel(req, targetLabel)
                            }
                        )
                    }
                }

                // Recent Activity Section Header
                item(key = "recent_activity_header") {
                    Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                    SwissSectionHeader(
                        title = "Recent activity",
                        actionLabel = if (transactions.isNotEmpty()) "See all" else null,
                        onActionClick = if (transactions.isNotEmpty()) onNavigateToHistory else null
                    )
                }

                // Activity States
                if (isLoading && transactions.isEmpty()) {
                    item(key = "tx_loading") {
                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(EasyPaySpacing.xl),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
                                Text(
                                    text = "Loading recent activity…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (transactions.isEmpty()) {
                    item(key = "tx_empty") {
                        SwissSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            EmptyStateView(
                                icon = EasyPayIcons.Receipt,
                                title = "No transactions yet",
                                subtitle = "Transfers and completed requests for this wallet will appear here.",
                                actionLabel = "Send Money",
                                onAction = { onNavigateToSendMoney(activeWallet?.id, null) }
                            )
                        }
                    }
                } else {
                    items(
                        items = transactions,
                        key = { it.transactionId }
                    ) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            onClick = { selectedTransaction = transaction }
                        )
                    }
                }
            }
        }

        // Transaction Receipt Detail Sheet
        selectedTransaction?.let { tx ->
            TransactionDetailSheet(
                transaction = tx,
                onSendAction = { targetId, recipientId -> onNavigateToSendMoney(targetId, recipientId) },
                onRequestAction = { targetId, recipientId -> onNavigateToRequestMoney(targetId, recipientId) },
                onDismiss = { selectedTransaction = null }
            )
        }

        // Confirmation Dialog for Sensitive Money Request Actions
        pendingDialogAction?.let { action ->
            when (action) {
                is PendingRequestAction.Accept -> {
                    val formattedAmount = CurrencyFormatter.formatAmount(action.item.amount, action.item.currency)
                    SwissConfirmDialog(
                        title = "Pay money request?",
                        message = "You are about to send $formattedAmount to ${action.requesterLabel}. This payment will be deducted from your wallet immediately.",
                        confirmLabel = "Pay $formattedAmount",
                        onConfirm = {
                            val reqId = action.item.id
                            pendingDialogAction = null
                            viewModel.acceptRequest(reqId) { success, msg ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (success) "Payment of $formattedAmount completed."
                                        else (msg ?: "We couldn't complete this payment. Please try again.")
                                    )
                                }
                            }
                        },
                        onDismiss = { pendingDialogAction = null }
                    )
                }
                is PendingRequestAction.Reject -> {
                    val formattedAmount = CurrencyFormatter.formatAmount(action.item.amount, action.item.currency)
                    SwissConfirmDialog(
                        title = "Decline money request?",
                        message = "Decline the request for $formattedAmount from ${action.requesterLabel}? No funds will be sent.",
                        confirmLabel = "Decline",
                        isDestructive = true,
                        onConfirm = {
                            val reqId = action.item.id
                            pendingDialogAction = null
                            viewModel.rejectRequest(reqId) { success, msg ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (success) "Money request declined."
                                        else (msg ?: "We couldn't decline that request. Please try again.")
                                    )
                                }
                            }
                        },
                        onDismiss = { pendingDialogAction = null }
                    )
                }
                is PendingRequestAction.Cancel -> {
                    val formattedAmount = CurrencyFormatter.formatAmount(action.item.amount, action.item.currency)
                    SwissConfirmDialog(
                        title = "Cancel your request?",
                        message = "Cancel your pending request for $formattedAmount? The recipient will no longer be able to pay it.",
                        confirmLabel = "Cancel Request",
                        isDestructive = true,
                        onConfirm = {
                            val reqId = action.item.id
                            pendingDialogAction = null
                            viewModel.cancelRequest(reqId) { success, msg ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (success) "Money request cancelled."
                                        else (msg ?: "We couldn't cancel that request. Please try again.")
                                    )
                                }
                            }
                        },
                        onDismiss = { pendingDialogAction = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun IncomingRequestCard(
    request: MoneyRequestItem,
    requesterLabel: String,
    isProcessing: Boolean,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    val formattedAmount = CurrencyFormatter.formatAmount(request.amount, request.currency)
    SwissSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(EasyPayRadius.md)
    ) {
        Column(modifier = Modifier.padding(EasyPaySpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "From $requesterLabel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.formatShortDate(request.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formattedAmount,
                        style = EasyPayTextStyles.monetaryRow,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusBadge(status = request.status)
                }
            }

            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
            ) {
                SecondaryBankingButton(
                    text = "Decline",
                    onClick = onRejectClick,
                    enabled = !isProcessing,
                    modifier = Modifier.weight(1f)
                )
                PrimaryBankingButton(
                    text = "Pay",
                    onClick = onAcceptClick,
                    isLoading = isProcessing,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun OutgoingRequestCard(
    request: MoneyRequestItem,
    targetLabel: String,
    isProcessing: Boolean,
    onCancelClick: () -> Unit
) {
    val formattedAmount = CurrencyFormatter.formatAmount(request.amount, request.currency)
    SwissSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(EasyPayRadius.md)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EasyPaySpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formattedAmount,
                    style = EasyPayTextStyles.monetaryRow,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Requested · $targetLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusBadge(status = request.status)
            }
            Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
            SecondaryBankingButton(
                text = "Cancel",
                onClick = onCancelClick,
                isLoading = isProcessing
            )
        }
    }
}
