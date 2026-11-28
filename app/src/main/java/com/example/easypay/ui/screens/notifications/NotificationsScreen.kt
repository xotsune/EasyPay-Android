package com.example.easypay.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.easypay.data.models.NotificationItem
import com.example.easypay.ui.components.*
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.ui.viewmodels.MainViewModel
import com.example.easypay.utils.CurrencyFormatter
import java.util.Locale

fun formatNotificationTitle(key: String): String {
    return when (key) {
        "transfer.sent", "notifications.transfer.sent.title" -> "Transfer Successful"
        "transfer.received", "notifications.transfer.received.title" -> "Money Received"
        "transfer.failed", "notifications.transfer.failed.title" -> "Transfer Failed"
        "money_request.created", "notifications.money_request.created.title" -> "Money Request Created"
        "money_request.accepted", "notifications.money_request.accepted.title" -> "Money Request Paid"
        "money_request.rejected", "notifications.money_request.rejected.title" -> "Money Request Declined"
        "money_request.cancelled", "notifications.money_request.cancelled.title" -> "Money Request Cancelled"
        "money_request.expired", "notifications.money_request.expired.title" -> "Money Request Expired"
        "account.password_changed", "notifications.account.password_changed.title" -> "Password Changed"
        "account.password_reset", "notifications.account.password_reset.title" -> "Password Reset Requested"
        else -> key.removePrefix("notifications.")
            .removeSuffix(".title")
            .removeSuffix(".message")
            .replace("_", " ")
            .replace(".", " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }
}

fun formatNotificationMessage(key: String, titleKey: String): String {
    if (key.isBlank()) return "Your account activity has been updated."
    // If it's already a full sentence (doesn't look like a raw key), return as is
    if (!key.contains("notifications.") && !key.contains("_message") && key.contains(" ")) {
        return key
    }
    return when (titleKey) {
        "transfer.sent", "notifications.transfer.sent.title" -> "Your transfer was completed successfully."
        "transfer.received", "notifications.transfer.received.title" -> "Funds were credited to your account balance."
        "transfer.failed", "notifications.transfer.failed.title" -> "Your transfer couldn't be completed. Your money has not been deducted."
        "money_request.created", "notifications.money_request.created.title" -> "Your money request has been submitted."
        "money_request.accepted", "notifications.money_request.accepted.title" -> "A money request was paid and completed."
        "money_request.rejected", "notifications.money_request.rejected.title" -> "A money request was declined."
        "money_request.cancelled", "notifications.money_request.cancelled.title" -> "The money request has been cancelled."
        "money_request.expired", "notifications.money_request.expired.title" -> "The money request expired without payment."
        "account.password_changed", "notifications.account.password_changed.title" -> "Your banking password was successfully updated."
        "account.password_reset", "notifications.account.password_reset.title" -> "A password reset token was requested for your account."
        else -> "You have a new update regarding your account activity."
    }
}

@Composable
fun NotificationsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SwissTopAppBar(
                title = "Notifications",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (unreadCount > 0) {
                        TextButton(
                            onClick = { viewModel.markAllNotificationsRead() },
                            modifier = Modifier.heightIn(min = EasyPaySpacing.minTouchTarget)
                        ) {
                            Text(
                                text = "Mark all read",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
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
                when {
                    isLoading && notifications.isEmpty() -> {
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
                                    text = "Loading notifications…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    errorMessage != null && notifications.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorStateView(
                                title = "Couldn't load notifications",
                                message = errorMessage!!,
                                onRetry = { viewModel.loadDashboardData() }
                            )
                        }
                    }

                    notifications.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyStateView(
                                icon = Icons.Outlined.Notifications,
                                title = "No notifications yet",
                                subtitle = "Transfer updates, money requests, and security alerts will appear here."
                            )
                        }
                    }

                    else -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = EasyPaySpacing.screenHorizontal,
                                    vertical = EasyPaySpacing.sm
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (unreadCount > 0) {
                                    "$unreadCount UNREAD"
                                } else {
                                    "ALL CAUGHT UP"
                                },
                                style = EasyPayTextStyles.sectionOverline,
                                color = if (unreadCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = "${notifications.size} total",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(
                                start = EasyPaySpacing.screenHorizontal,
                                end = EasyPaySpacing.screenHorizontal,
                                bottom = EasyPaySpacing.xxl
                            ),
                            verticalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                        ) {
                            items(
                                items = notifications,
                                key = { it.id }
                            ) { notif ->
                                NotificationCard(
                                    notification = notif,
                                    onClick = {
                                        if (!notif.isRead) {
                                            viewModel.markNotificationRead(notif.id)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationItem,
    onClick: () -> Unit
) {
    val ext = EasyPayThemeTokens.colors
    val isUnread = !notification.isRead
    val title = formatNotificationTitle(notification.titleKey)
    val message = formatNotificationMessage(notification.messageKey, notification.titleKey)
    val formattedDate = CurrencyFormatter.formatDateTime(notification.createdAt)

    val containerColor = if (isUnread) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = if (isUnread) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    } else {
        ext.cardBorder
    }

    SwissSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "${if (isUnread) "Unread notification: " else ""}$title. $message. $formattedDate"
            },
        containerColor = containerColor,
        borderColor = borderColor,
        shape = RoundedCornerShape(EasyPayRadius.md),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(EasyPaySpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isUnread) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (isUnread) {
                    Spacer(modifier = Modifier.width(EasyPaySpacing.xs))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(EasyPayRadius.xs)
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

            Text(
                text = formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
