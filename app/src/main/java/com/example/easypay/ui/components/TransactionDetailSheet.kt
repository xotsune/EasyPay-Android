package com.example.easypay.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.easypay.data.models.Transaction
import com.example.easypay.ui.theme.EasyPayBorder
import com.example.easypay.ui.theme.EasyPayIcons
import com.example.easypay.ui.theme.EasyPayRadius
import com.example.easypay.ui.theme.EasyPaySpacing
import com.example.easypay.ui.theme.EasyPayTextStyles
import com.example.easypay.ui.theme.EasyPayThemeTokens
import com.example.easypay.utils.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: Transaction,
    onSendAction: (String?, String?) -> Unit,
    onRequestAction: (String?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = EasyPayThemeTokens.colors
    val isIncoming = transaction.direction.equals("incoming", ignoreCase = true)
    val isFailed = transaction.status.equals("failed", ignoreCase = true) ||
        transaction.status.equals("declined", ignoreCase = true) ||
        transaction.status.equals("rejected", ignoreCase = true)

    val amountText = CurrencyFormatter.formatSignedAmount(
        amount = transaction.amount,
        currencyCode = transaction.currency,
        isIncoming = isIncoming
    )
    val amountColor = when {
        isFailed -> ext.negative
        isIncoming -> ext.positive
        else -> MaterialTheme.colorScheme.onSurface
    }
    val directionHeading = if (isIncoming) "Money Received" else "Money Sent"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = EasyPayRadius.xl, topEnd = EasyPayRadius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = EasyPaySpacing.screenHorizontal)
                .padding(bottom = EasyPaySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = directionHeading.uppercase(),
                style = EasyPayTextStyles.sectionOverline,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(EasyPaySpacing.xs))

            Text(
                text = amountText,
                style = EasyPayTextStyles.balanceHero,
                color = amountColor
            )
            Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

            StatusBadge(status = transaction.status)

            Spacer(modifier = Modifier.height(EasyPaySpacing.xl))

            // Architectural Swiss receipt ledger
            SwissSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(horizontal = EasyPaySpacing.md, vertical = EasyPaySpacing.xs)) {
                    if (transaction.counterparty != null) {
                        SwissDetailRow(
                            label = if (isIncoming) "From" else "To",
                            value = transaction.counterparty.displayName,
                            valueFontWeight = FontWeight.SemiBold
                        )
                        HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                    }

                    SwissDetailRow(
                        label = "Type",
                        value = CurrencyFormatter.formatTransactionType(transaction.type)
                    )
                    HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)

                    SwissDetailRow(
                        label = "Date & Time",
                        value = CurrencyFormatter.formatDateTime(transaction.createdAt)
                    )

                    if (!transaction.description.isNullOrBlank()) {
                        HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)
                        SwissDetailRow(
                            label = "Note",
                            value = transaction.description
                        )
                    }

                    HorizontalDivider(thickness = EasyPayBorder.hairline, color = ext.subtleDivider)

                    SwissDetailRow(
                        label = "Reference ID",
                        value = CurrencyFormatter.formatShortId(transaction.transactionId),
                        valueIsMonospace = true,
                        trailingContent = {
                            IconButton(
                                onClick = {
                                    copyTextToClipboard(
                                        context = context,
                                        label = "Transaction ID",
                                        text = transaction.transactionId,
                                        confirmationMessage = "Transaction reference copied"
                                    )
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = EasyPayIcons.Copy,
                                    contentDescription = "Copy transaction ID",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(EasyPaySpacing.lg))

            if (transaction.counterparty != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(EasyPaySpacing.sm)
                ) {
                    PrimaryBankingButton(
                        text = "Send Again",
                        onClick = {
                            onDismiss()
                            onSendAction(null, transaction.counterparty.id)
                        },
                        leadingIcon = EasyPayIcons.ArrowUpRight,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryBankingButton(
                        text = "Request",
                        onClick = {
                            onDismiss()
                            onRequestAction(null, transaction.counterparty.id)
                        },
                        leadingIcon = EasyPayIcons.ArrowDownLeft,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(EasyPaySpacing.sm))

                SecondaryBankingButton(
                    text = "Copy Recipient ID",
                    leadingIcon = EasyPayIcons.Copy,
                    onClick = {
                        copyTextToClipboard(
                            context = context,
                            label = "Counterparty ID",
                            text = transaction.counterparty.id,
                            confirmationMessage = "Counterparty ID copied"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(EasyPaySpacing.sm))
            }

            SecondaryBankingButton(
                text = "Share Receipt",
                leadingIcon = Icons.Outlined.Share,
                onClick = {
                    val receiptText = buildString {
                        appendLine("EasyPay Transaction Receipt")
                        appendLine("---------------------------")
                        appendLine("Direction: $directionHeading")
                        appendLine("Amount: $amountText (${transaction.currency})")
                        appendLine("Status: ${transaction.status.replaceFirstChar { it.uppercase() }}")
                        transaction.counterparty?.let {
                            appendLine("${if (isIncoming) "From" else "To"}: ${it.displayName}")
                        }
                        appendLine("Type: ${CurrencyFormatter.formatTransactionType(transaction.type)}")
                        appendLine("Date: ${CurrencyFormatter.formatDateTime(transaction.createdAt)}")
                        append("Reference: ${transaction.transactionId}")
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "EasyPay Receipt")
                        putExtra(Intent.EXTRA_TEXT, receiptText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Transaction Receipt"))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
