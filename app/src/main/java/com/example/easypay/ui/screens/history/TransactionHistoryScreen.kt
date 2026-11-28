package com.example.easypay.ui.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.easypay.data.models.Transaction
import com.example.easypay.ui.components.*
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.viewmodels.MainViewModel

@Composable
fun TransactionHistoryScreen(
    viewModel: MainViewModel,
    onNavigateToSendMoney: (String?, String?) -> Unit,
    onNavigateToRequestMoney: (String?, String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val transactions by viewModel.transactions.collectAsState()
    val wallets by viewModel.wallets.collectAsState()
    val selectedWalletIndex by viewModel.selectedWalletIndex.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    val filters = remember { listOf("All", "Sent", "Received", "Pending") }
    val filteredTransactions = remember(transactions, selectedFilter) {
        when (selectedFilter) {
            "Sent" -> transactions.filter { it.direction.equals("outgoing", ignoreCase = true) }
            "Received" -> transactions.filter { it.direction.equals("incoming", ignoreCase = true) }
            "Pending" -> transactions.filter { it.status.equals("pending", ignoreCase = true) }
            else -> transactions
        }
    }

    val activeWallet = wallets.getOrNull(selectedWalletIndex) ?: wallets.firstOrNull()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SwissTopAppBar(
                title = "Transaction History",
                onNavigateBack = onNavigateBack,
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
                            contentDescription = "Refresh transactions",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = EasyPaySpacing.maxContentWidth)
            ) {
                // Filter bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs),
                    contentPadding = PaddingValues(
                        horizontal = EasyPaySpacing.screenHorizontal,
                        vertical = EasyPaySpacing.sm
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filters) { filterName ->
                        val count = when (filterName) {
                            "Sent" -> transactions.count { it.direction.equals("outgoing", ignoreCase = true) }
                            "Received" -> transactions.count { it.direction.equals("incoming", ignoreCase = true) }
                            "Pending" -> transactions.count { it.status.equals("pending", ignoreCase = true) }
                            else -> transactions.size
                        }
                        FilterChip(
                            selected = selectedFilter == filterName,
                            onClick = { selectedFilter = filterName },
                            label = {
                                Text(
                                    text = if (transactions.isNotEmpty()) "$filterName ($count)" else filterName,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = RoundedCornerShape(EasyPayRadius.sm),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                if (errorMessage != null && transactions.isNotEmpty()) {
                    Box(modifier = Modifier.padding(horizontal = EasyPaySpacing.screenHorizontal)) {
                        FeedbackBanner(
                            message = errorMessage!!,
                            type = BannerType.Error,
                            actionLabel = "Retry",
                            onAction = { viewModel.loadDashboardData() }
                        )
                    }
                    Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                }

                when {
                    isLoading && transactions.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.5.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
                                Text(
                                    text = "Loading transactions…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    errorMessage != null && transactions.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorStateView(
                                title = "Couldn't load history",
                                message = errorMessage!!,
                                onRetry = { viewModel.loadDashboardData() }
                            )
                        }
                    }

                    filteredTransactions.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyStateView(
                                icon = EasyPayIcons.Receipt,
                                title = if (selectedFilter == "All") "No transactions yet" else "No $selectedFilter transactions",
                                subtitle = if (selectedFilter == "All") {
                                    "Your completed transfers and payments will appear here."
                                } else {
                                    "There are no transactions matching the $selectedFilter filter."
                                },
                                actionLabel = if (selectedFilter != "All") "Show All" else null,
                                onAction = if (selectedFilter != "All") {
                                    { selectedFilter = "All" }
                                } else null
                            )
                        }
                    }

                    else -> {
                        // Summary count strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = EasyPaySpacing.screenHorizontal, vertical = EasyPaySpacing.xxs),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val countText = if (filteredTransactions.size == 1) {
                                "1 transaction"
                            } else {
                                "${filteredTransactions.size} transactions"
                            }
                            Text(
                                text = countText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (activeWallet != null) {
                                Text(
                                    text = "${activeWallet.currencyCode} wallet",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(
                                start = EasyPaySpacing.screenHorizontal,
                                end = EasyPaySpacing.screenHorizontal,
                                top = EasyPaySpacing.xs,
                                bottom = EasyPaySpacing.xxl
                            ),
                            verticalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                        ) {
                            items(
                                items = filteredTransactions,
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
            }
        }

        selectedTransaction?.let { tx ->
            TransactionDetailSheet(
                transaction = tx,
                onSendAction = { targetId, recipientId -> onNavigateToSendMoney(targetId, recipientId) },
                onRequestAction = { targetId, recipientId -> onNavigateToRequestMoney(targetId, recipientId) },
                onDismiss = { selectedTransaction = null }
            )
        }
    }
}
