package com.example.easypay.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.easypay.data.models.Transaction
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.utils.CurrencyFormatter

fun copyTextToClipboard(context: Context, label: String, text: String, confirmationMessage: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, confirmationMessage, Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwissTopAppBar(
    title: String,
    onNavigateBack: (() -> Unit)? = null,
    backContentDescription: String = "Navigate back",
    actions: @Composable RowScope.() -> Unit = {}
) {
    val extendedColors = EasyPayThemeTokens.colors
    Column {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            },
            navigationIcon = {
                if (onNavigateBack != null) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.sizeIn(
                            minWidth = EasyPaySpacing.minTouchTarget,
                            minHeight = EasyPaySpacing.minTouchTarget
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = backContentDescription,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onBackground,
                navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                actionIconContentColor = MaterialTheme.colorScheme.onBackground
            )
        )
        HorizontalDivider(
            thickness = EasyPayBorder.hairline,
            color = extendedColors.subtleDivider
        )
    }
}

@Composable
fun SwissSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = EasyPayThemeTokens.colors.cardBorder,
    shape: RoundedCornerShape = RoundedCornerShape(EasyPayRadius.lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = BorderStroke(EasyPayBorder.hairline, borderColor)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = border
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = border
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun PrimaryBankingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isDestructive: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val containerColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }
    val contentColor = if (isDestructive) {
        MaterialTheme.colorScheme.onError
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(EasyPayRadius.md),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.72f)
        ),
        contentPadding = PaddingValues(horizontal = EasyPaySpacing.lg, vertical = 14.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(EasyPaySpacing.xs))
            Text(
                text = "Please wait…",
                style = MaterialTheme.typography.labelLarge
            )
        } else {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(EasyPaySpacing.xs))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SecondaryBankingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isDestructive: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val borderColor = when {
        !enabled -> MaterialTheme.colorScheme.outlineVariant
        isDestructive -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outline
    }
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        isDestructive -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(EasyPayRadius.md),
        border = BorderStroke(EasyPayBorder.hairline, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        ),
        contentPadding = PaddingValues(horizontal = EasyPaySpacing.md, vertical = 14.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(EasyPaySpacing.xs))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SwissSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = EasyPayTextStyles.sectionOverline,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() }
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.heightIn(min = EasyPaySpacing.minTouchTarget),
                contentPadding = PaddingValues(horizontal = EasyPaySpacing.xs, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val ext = EasyPayThemeTokens.colors
    val normalized = status.lowercase()
    val (bgColor, fgColor, label) = when (normalized) {
        "posted", "completed", "successful", "success", "accepted" -> Triple(
            ext.positiveContainer,
            ext.onPositiveContainer,
            "Completed"
        )
        "pending", "processing" -> Triple(
            ext.warningContainer,
            ext.onWarningContainer,
            if (normalized == "processing") "Processing" else "Pending"
        )
        "failed", "declined", "rejected" -> Triple(
            ext.negativeContainer,
            ext.onNegativeContainer,
            when (normalized) {
                "declined" -> "Declined"
                "rejected" -> "Rejected"
                else -> "Failed"
            }
        )
        "reversed", "cancelled", "canceled", "expired" -> Triple(
            MaterialTheme.colorScheme.surfaceContainer,
            MaterialTheme.colorScheme.onSurfaceVariant,
            status.replaceFirstChar { it.uppercase() }
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceContainer,
            MaterialTheme.colorScheme.onSurfaceVariant,
            status.replaceFirstChar { it.uppercase() }
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(EasyPayRadius.xs),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fgColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun BalanceCard(
    walletId: String,
    currencyCode: String,
    balance: String,
    isLoading: Boolean,
    isBalanceVisible: Boolean,
    onToggleBalanceVisibility: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = EasyPayThemeTokens.colors

    val displayBalance = when {
        isLoading && balance.isEmpty() -> "Loading…"
        !isBalanceVisible -> "${CurrencyFormatter.currencySymbol(currencyCode)}••••••"
        balance.isNotEmpty() -> CurrencyFormatter.formatAmount(balance, currencyCode)
        else -> CurrencyFormatter.formatAmount("0.00", currencyCode)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(EasyPayRadius.lg),
        color = ext.heroCardBackground,
        contentColor = ext.heroCardContent,
        border = BorderStroke(EasyPayBorder.hairline, ext.heroCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EasyPaySpacing.cardPadding)
        ) {
            // Top bar: Currency pill & Accessible visibility toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ext.heroCardPillBackground,
                    shape = RoundedCornerShape(EasyPayRadius.xs)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ext.heroCardAccent)
                        )
                        Text(
                            text = "$currencyCode ACCOUNT",
                            style = EasyPayTextStyles.sectionOverline,
                            color = ext.heroCardContent
                        )
                    }
                }

                TextButton(
                    onClick = onToggleBalanceVisibility,
                    modifier = Modifier.heightIn(min = EasyPaySpacing.minTouchTarget),
                    colors = ButtonDefaults.textButtonColors(contentColor = ext.heroCardMuted),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (isBalanceVisible) EasyPayIcons.VisibilityOff else EasyPayIcons.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBalanceVisible) "Hide" else "Show",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.heroCardContent
                    )
                }
            }

            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

            Text(
                text = "AVAILABLE BALANCE",
                style = EasyPayTextStyles.sectionOverline,
                color = ext.heroCardMuted
            )
            Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
            Text(
                text = displayBalance,
                style = EasyPayTextStyles.balanceHero,
                color = ext.heroCardContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics {
                    contentDescription = if (isBalanceVisible) {
                        "Available balance $displayBalance"
                    } else {
                        "Available balance hidden"
                    }
                }
            )

            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))
            HorizontalDivider(
                thickness = EasyPayBorder.hairline,
                color = ext.heroCardBorder
            )
            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

            // Wallet ID row with accessible copy button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WALLET ID",
                        style = EasyPayTextStyles.sectionOverline,
                        color = ext.heroCardMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (walletId.isNotEmpty()) CurrencyFormatter.formatShortId(walletId) else "Unavailable",
                        style = EasyPayTextStyles.monospaceId,
                        color = ext.heroCardContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (walletId.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            copyTextToClipboard(
                                context = context,
                                label = "Wallet ID",
                                text = walletId,
                                confirmationMessage = "Wallet ID copied"
                            )
                        },
                        modifier = Modifier.heightIn(min = EasyPaySpacing.minTouchTarget),
                        colors = ButtonDefaults.textButtonColors(contentColor = ext.heroCardAccent),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = EasyPayIcons.Copy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Copy ID",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = EasyPayThemeTokens.colors
    val isIncoming = transaction.direction.equals("incoming", ignoreCase = true)
    val isFailed = transaction.status.equals("failed", ignoreCase = true) ||
        transaction.status.equals("declined", ignoreCase = true) ||
        transaction.status.equals("rejected", ignoreCase = true)

    val formattedAmount = CurrencyFormatter.formatSignedAmount(
        amount = transaction.amount,
        currencyCode = transaction.currency,
        isIncoming = isIncoming
    )
    val amountColor = when {
        isFailed -> ext.negative
        isIncoming -> ext.positive
        else -> MaterialTheme.colorScheme.onSurface
    }

    val iconBg = when {
        isFailed -> ext.negativeContainer
        isIncoming -> ext.positiveContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val iconTint = when {
        isFailed -> ext.onNegativeContainer
        isIncoming -> ext.onPositiveContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val iconVector = if (isIncoming) EasyPayIcons.ArrowDownLeft else EasyPayIcons.ArrowUpRight

    val counterpartyLabel = transaction.counterparty?.displayName?.takeIf { it.isNotBlank() }
        ?: CurrencyFormatter.formatTransactionType(transaction.type)
    val directionPrefix = if (isIncoming) "From" else "To"
    val primaryTitle = if (transaction.counterparty != null) {
        "$directionPrefix $counterpartyLabel"
    } else {
        counterpartyLabel
    }

    val showStatusBadge = !transaction.status.equals("posted", ignoreCase = true) &&
        !transaction.status.equals("completed", ignoreCase = true)

    SwissSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(EasyPayRadius.md),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EasyPaySpacing.md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(EasyPayRadius.sm))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(EasyPaySpacing.sm))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.xs)
                ) {
                    Text(
                        text = CurrencyFormatter.formatShortDate(transaction.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (showStatusBadge) {
                        StatusBadge(status = transaction.status)
                    }
                }
            }

            Spacer(modifier = Modifier.width(EasyPaySpacing.sm))

            Text(
                text = formattedAmount,
                style = EasyPayTextStyles.monetaryRow,
                color = amountColor,
                maxLines = 1
            )
        }
    }
}

enum class BannerType { Error, Warning, Info, Success }

@Composable
fun FeedbackBanner(
    message: String,
    type: BannerType,
    modifier: Modifier = Modifier,
    title: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val ext = EasyPayThemeTokens.colors
    val (container, content, icon) = when (type) {
        BannerType.Error -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Outlined.Warning
        )
        BannerType.Warning -> Triple(
            ext.warningContainer,
            ext.onWarningContainer,
            Icons.Outlined.Warning
        )
        BannerType.Info -> Triple(
            ext.infoContainer,
            ext.onInfoContainer,
            Icons.Outlined.Info
        )
        BannerType.Success -> Triple(
            ext.positiveContainer,
            ext.onPositiveContainer,
            Icons.Outlined.CheckCircle
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(EasyPayRadius.md),
        color = container,
        contentColor = content
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EasyPaySpacing.md),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(modifier = Modifier.width(EasyPaySpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = content
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = content
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
                    TextButton(
                        onClick = onAction,
                        modifier = Modifier.heightIn(min = 40.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = content)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepProgressBar(
    currentStep: Int,
    totalSteps: Int,
    stepLabel: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Step $currentStep of $totalSteps: $stepLabel"
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STEP $currentStep OF $totalSteps",
                style = EasyPayTextStyles.sectionOverline,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (step in 1..totalSteps) {
                val filled = step <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(EasyPayRadius.pill))
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
fun SwissMonogramAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(EasyPayRadius.md))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(
                width = EasyPayBorder.hairline,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(EasyPayRadius.md)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = CurrencyFormatter.initialsFor(name),
            style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun SwissDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueIsMonospace: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    valueFontWeight: FontWeight = FontWeight.Medium,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = EasyPaySpacing.md)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = value,
                style = if (valueIsMonospace) EasyPayTextStyles.monospaceId else MaterialTheme.typography.bodyMedium,
                fontWeight = valueFontWeight,
                color = valueColor,
                textAlign = TextAlign.End
            )
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(EasyPaySpacing.xxs))
                trailingContent()
            }
        }
    }
}

@Composable
fun SwissTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge
) {
    val isError = !errorText.isNullOrBlank()
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) } },
            supportingText = when {
                isError -> {
                    {
                        Text(
                            text = errorText!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                }
                !helperText.isNullOrBlank() -> {
                    {
                        Text(
                            text = helperText,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                else -> null
            },
            isError = isError,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            textStyle = textStyle,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            shape = RoundedCornerShape(EasyPayRadius.md),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SwissConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    cancelLabel: String = "Cancel",
    isDestructive: Boolean = false,
    isLoading: Boolean = false
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        shape = RoundedCornerShape(EasyPayRadius.lg),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isLoading,
                shape = RoundedCornerShape(EasyPayRadius.sm),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = if (isDestructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = if (isDestructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(confirmLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Text(cancelLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EasyPaySpacing.xl, vertical = EasyPaySpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(EasyPayRadius.md))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(EasyPaySpacing.md))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(EasyPaySpacing.xxs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))
            SecondaryBankingButton(
                text = actionLabel,
                onClick = onAction
            )
        }
    }
}

@Composable
fun ErrorStateView(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EasyPaySpacing.xl, vertical = EasyPaySpacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(EasyPayRadius.md))
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(EasyPaySpacing.md))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(EasyPaySpacing.xs))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(EasyPaySpacing.lg))
        PrimaryBankingButton(
            text = "Try Again",
            onClick = onRetry
        )
    }
}

@Composable
fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false
) {
    val containerColor = if (emphasized) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (emphasized) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (emphasized) {
        MaterialTheme.colorScheme.primary
    } else {
        EasyPayThemeTokens.colors.cardBorder
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 76.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = label
            },
        shape = RoundedCornerShape(EasyPayRadius.md),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(EasyPayBorder.hairline, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
